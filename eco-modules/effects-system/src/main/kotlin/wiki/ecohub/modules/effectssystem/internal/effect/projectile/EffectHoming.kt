package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import dev.romainguy.kotlin.math.Float3
import dev.romainguy.kotlin.math.dot
import dev.romainguy.kotlin.math.length
import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.AbstractArrow
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.ProjectileLaunchEvent
import org.bukkit.util.RayTraceResult
import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ConfigWarning
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.game.world.fluidCollisionModeOf
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.math.normalize
import wiki.ecohub.math.toVector
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private const val MIN_DISTANCE = 0.5
private const val MIN_LENGTH = 1e-3f
private const val MIN_TERM = 1e-4f

/**
 * Makes fired arrows lock on to the target they are aimed at and curve towards it.
 *
 * Reads `distance`, `targets`, `target_change`, `turn_rate`, `target_mode`, `live_mode` and
 * `acquire_angle`.
 */
object EffectHoming : Effect<EffectHoming.HomingCompileData>("homing") {
    override val description = "Makes fired arrows lock on to the target they are aimed at and curve towards it."
    override val categories = setOf("combat")

    override val arguments = arguments {
        require(
            name = "distance",
            message = "You must specify the distance to hone from!",
            description = "The maximum range at which the arrow will lock on to and follow a target. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        optional(
            "targets",
            description = "A list of entities the arrow will home in on. Leave empty to target all entities. In entity target mode this list is also the priority order, first entry highest.",
            type = ArgType.ENTITY_LIST,
            default = "[]"
        )
        optional(
            "target_change",
            description = "Whether the arrow may lock on to a new target after losing its current one.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "turn_rate",
            description = "The maximum number of degrees the arrow can turn each tick. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "15"
        )
        optional(
            "target_mode",
            description = "How the arrow picks between valid targets.",
            type = ArgType.STRING,
            default = "closest_to_crosshair",
            enumClass = HomingTargetMode::class
        )
        optional(
            "live_mode",
            description = "In closest_to_crosshair mode, whether the arrow keeps switching to whichever target the shooter is currently looking closest to.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "acquire_angle",
            description = "How many degrees off the arrow's heading a target can be and still be locked on to. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "30"
        )
    }

    override val parameters = setOf(
        TriggerParameter.PROJECTILE
    )

    private const val META_KEY_DISTANCE = "libreforge-homing-arrows-distance"
    private const val META_KEY_TARGETS = "libreforge-homing-arrows-targets"
    private const val META_KEY_TURN_RATE = "libreforge-homing-arrows-turn-rate"
    private const val META_KEY_ACQUIRE_ANGLE = "libreforge-homing-arrows-acquire-angle"
    private const val META_KEY_TARGET_MODE = "libreforge-homing-arrows-target-mode"
    private const val META_KEY_LIVE_MODE = "libreforge-homing-arrows-live-mode"
    private const val META_KEY_TARGET_CHANGE = "libreforge-homing-arrows-target-change"
    private const val META_KEY_TRACKED = "libreforge-homing-arrows-tracked"

    private const val DEFAULT_TURN_RATE = 15.0
    private const val DEFAULT_ACQUIRE_ANGLE = 30.0

    // Ticks after launch before homing kicks in, so the arrow clears the shooter first.
    private const val START_DELAY = 2L

    // Homing gives up after this many ticks, even if the arrow is still flying.
    private const val MAX_LIFETIME_TICKS = 100

    // How long a locked target may stay out of line of sight before the lock is dropped.
    private const val MAX_TICKS_OUT_OF_SIGHT = 10

    // Upper bound on how far ahead (in ticks) the intercept prediction may lead a target.
    private const val MAX_LEAD_TICKS = 20f

    private val EXCLUDED_TYPES = setOf("minecraft:enderman", "minecraft:armor_stand")

    /**
     * Implementation notes:
     * - `if (arrow.hasMetadata(META_KEY_DISTANCE))`: Multiple homing effects on one arrow stack: ranges add, the best turn rate and angle win,
     *   and the first effect's target mode and priority order win.
     */
    override fun onTrigger(config: Config, data: TriggerData, compileData: HomingCompileData): Boolean {
        val arrow = data.projectile as? AbstractArrow ?: return false

        var distance = config.getDoubleFromExpression("distance", data)

        if (distance < MIN_DISTANCE) {
            return false
        }

        var turnRate = if (config.has("turn_rate")) {
            config.getDoubleFromExpression("turn_rate", data)
        } else {
            DEFAULT_TURN_RATE
        }

        var acquireAngle = if (config.has("acquire_angle")) {
            config.getDoubleFromExpression("acquire_angle", data)
        } else {
            DEFAULT_ACQUIRE_ANGLE
        }

        var targetChange = config.getBoolOrNull("target_change") == true
        var liveMode = compileData.liveMode
        var targetMode = compileData.targetMode
        val targets = compileData.targets.toMutableList()

        if (arrow.hasMetadata(META_KEY_DISTANCE)) {
            distance += arrow.getPluginMetadata(META_KEY_DISTANCE) as? Double ?: 0.0
            turnRate = maxOf(a = turnRate, b = arrow.getPluginMetadata(META_KEY_TURN_RATE) as? Double ?: 0.0)
            acquireAngle = maxOf(a = acquireAngle, b = arrow.getPluginMetadata(META_KEY_ACQUIRE_ANGLE) as? Double ?: 0.0)
            targetChange = targetChange || arrow.getPluginMetadata(META_KEY_TARGET_CHANGE) as? Boolean == true
            liveMode = liveMode || arrow.getPluginMetadata(META_KEY_LIVE_MODE) as? Boolean == true
            targetMode = arrow.getPluginMetadata(META_KEY_TARGET_MODE) as? HomingTargetMode ?: targetMode
            @Suppress("UNCHECKED_CAST")
            val existingTargets = (arrow.getPluginMetadata(META_KEY_TARGETS) as? List<TestableEntity>).orEmpty()
            targets.addAll(0, existingTargets)
        }

        arrow.setPluginMetadata(META_KEY_DISTANCE, distance)
        arrow.setPluginMetadata(META_KEY_TARGETS, targets)
        arrow.setPluginMetadata(META_KEY_TURN_RATE, turnRate)
        arrow.setPluginMetadata(META_KEY_ACQUIRE_ANGLE, acquireAngle)
        arrow.setPluginMetadata(META_KEY_TARGET_CHANGE, targetChange)
        arrow.setPluginMetadata(META_KEY_LIVE_MODE, liveMode)
        arrow.setPluginMetadata(META_KEY_TARGET_MODE, targetMode)

        return true
    }

    /**
     * Starts homing for an arrow whose homing settings were stored on it at launch.
     *
     * @param event The launch event.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun handle(event: ProjectileLaunchEvent) {
        val arrow = event.entity as? AbstractArrow ?: return
        val shooter = arrow.shooter as? Player ?: return

        if (arrow.hasMetadata(META_KEY_TRACKED)) {
            return
        }

        val distance = arrow.getPluginMetadata(META_KEY_DISTANCE) as? Double ?: return

        @Suppress("UNCHECKED_CAST")
        val targets = arrow.getPluginMetadata(META_KEY_TARGETS) as? List<TestableEntity> ?: return
        val turnRate = arrow.getPluginMetadata(META_KEY_TURN_RATE) as? Double ?: DEFAULT_TURN_RATE
        val acquireAngle = arrow.getPluginMetadata(META_KEY_ACQUIRE_ANGLE) as? Double ?: DEFAULT_ACQUIRE_ANGLE
        val targetChange = arrow.getPluginMetadata(META_KEY_TARGET_CHANGE) as? Boolean == true
        val liveMode = arrow.getPluginMetadata(META_KEY_LIVE_MODE) as? Boolean == true
        val targetMode = arrow.getPluginMetadata(META_KEY_TARGET_MODE) as? HomingTargetMode
            ?: HomingTargetMode.CLOSEST_TO_CROSSHAIR

        arrow.setPluginMetadata(META_KEY_TRACKED, true)

        val tracker = HomingTracker(
            arrow,
            shooter,
            distance,
            targets,
            Math.toRadians(turnRate).toFloat(),
            Math.toRadians(acquireAngle),
            targetChange,
            targetMode,
            liveMode && targetMode == HomingTargetMode.CLOSEST_TO_CROSSHAIR
        )

        plugin.scheduler.onEntity(arrow).runTimer(runnable = { task ->
            if (!tracker.tick()) {
                task.cancel()
            }
        }, delay = START_DELAY, repeat = 1L)
    }

    private class HomingTracker(
        private val arrow: AbstractArrow,
        private val shooter: Player,
        private val range: Double,
        private val targets: List<TestableEntity>,
        private val maxTurnRadians: Float,
        private val maxAcquireRadians: Double,
        private val targetChange: Boolean,
        private val targetMode: HomingTargetMode,
        private val liveMode: Boolean
    ) {
        private var target: LivingEntity? = null
        private var lastTargetPosition: Float3? = null
        private var ticksOutOfSight = 0
        private var hasLocked = false
        private var ticksAlive = 0

        /**
         * Runs one tick of homing. Returns false once homing is finished for this arrow.
         *
         * Implementation notes:
         * - `if (target == null && hasLocked && !targetChange)`: Without target_change, an arrow that has already lost a lock flies on normally.
         * - `val currentTarget = chooseTarget(arrowPosition)`: Live mode: follow whichever target the shooter is looking closest to right now,
         *   keeping the current lock when nothing better is in view.
         * - `val targetVelocity = lastTargetPosition?.let { targetPosition - it } ?...`: Track the target's movement ourselves; server-side velocity is meaningless for players.
         */
        fun tick(): Boolean {
            ticksAlive++

            val hasLanded = arrow.isInBlock || arrow.isOnGround

            if (ticksAlive > MAX_LIFETIME_TICKS || arrow.isDead || hasLanded) {
                return false
            }

            val arrowPosition = arrow.location.toFloat3()

            if (target == null && hasLocked && !targetChange) {
                return false
            }

            val currentTarget = chooseTarget(arrowPosition) ?: return true

            val targetPosition = currentTarget.boundingBox.center.toFloat3()

            if (!isLockStillValid(currentTarget, arrowPosition, targetPosition)) {
                target = null
                lastTargetPosition = null
                return targetChange
            }

            val targetVelocity = lastTargetPosition?.let { targetPosition - it } ?: Float3()
            lastTargetPosition = targetPosition

            if (ticksOutOfSight > 0) {
                return true
            }

            steerTowards(arrowPosition, targetPosition, targetVelocity)
            return true
        }

        private fun chooseTarget(arrowPosition: Float3): LivingEntity? {
            val locked = target

            val isFollowingShooter = liveMode && shooter.isOnline && !shooter.isDead

            if (locked != null && !isFollowingShooter) {
                return locked
            }

            val preferred = findBestTarget(arrowPosition)

            if (preferred == null || preferred == locked) {
                return locked
            }

            lockOn(preferred)
            return preferred
        }

        /**
         * Finds the best eligible target for the current [targetMode]. Eligible means valid,
         * within range, inside the acquire cone around the arrow's heading, and in line of sight.
         * Ties are broken by the smallest angle off the arrow's heading.
         */
        private fun findBestTarget(arrowPosition: Float3): LivingEntity? {
            val heading = arrow.velocity.toFloat3()

            if (length(heading) < MIN_LENGTH) {
                return null
            }

            val headingDirection = heading.normalize()
            val rangeSquared = (range * range).toFloat()

            if (!arrow.location.isReachable(range)) {
                return null
            }

            return arrow.getNearbyEntities(range, range, range)
                .asSequence()
                .filterIsInstance<LivingEntity>()
                .filter { isValidTarget(it) }
                .map { entity ->
                    val position = entity.boundingBox.center.toFloat3()
                    val offset = position - arrowPosition
                    TargetCandidate(
                        entity,
                        position,
                        dot(offset, offset),
                        angleBetween(first = headingDirection, second = offset.normalize())
                    )
                }
                .filter { it.distanceSquared <= rangeSquared }
                .filter { it.headingAngle <= maxAcquireRadians }
                .sortedWith(modeComparator().thenBy { it.headingAngle })
                .firstOrNull { hasLineOfSight(from = arrowPosition, to = it.position) }
                ?.entity
        }

        private fun modeComparator(): Comparator<TargetCandidate> {
            return when (targetMode) {
                HomingTargetMode.CLOSEST_TO_ARROW -> compareBy { it.distanceSquared }

                HomingTargetMode.CLOSEST_TO_CROSSHAIR -> crosshairComparator()

                HomingTargetMode.LOWEST_HEALTH -> compareBy { it.entity.health }

                HomingTargetMode.HIGHEST_HEALTH -> compareByDescending { it.entity.health }

                HomingTargetMode.ENTITY -> compareBy { candidate ->
                    val priority = targets.indexOfFirst { it.matches(candidate.entity) }
                    if (priority < 0) Int.MAX_VALUE else priority
                }
            }
        }

        private fun crosshairComparator(): Comparator<TargetCandidate> {
            if (!shooter.isOnline || shooter.isDead) {
                return compareBy { it.headingAngle }
            }

            val eyePosition = shooter.eyeLocation.toFloat3()
            val lookDirection = shooter.eyeLocation.direction.toFloat3().normalize()

            return compareBy { angleBetween(first = lookDirection, second = (it.position - eyePosition).normalize()) }
        }

        private fun lockOn(newTarget: LivingEntity) {
            target = newTarget
            lastTargetPosition = null
            ticksOutOfSight = 0
            hasLocked = true
        }

        private fun isLockStillValid(candidate: LivingEntity, arrowPosition: Float3, targetPosition: Float3): Boolean {
            if (!candidate.isValid || candidate.world != arrow.world || !isValidTarget(candidate)) {
                return false
            }

            if (length(targetPosition - arrowPosition) > range) {
                return false
            }

            if (hasLineOfSight(from = arrowPosition, to = targetPosition)) {
                ticksOutOfSight = 0
            } else {
                ticksOutOfSight++
            }

            return ticksOutOfSight <= MAX_TICKS_OUT_OF_SIGHT
        }

        private fun isValidTarget(candidate: LivingEntity): Boolean {
            if (candidate.uniqueId == shooter.uniqueId || candidate.isDead || candidate.typeKey in EXCLUDED_TYPES) {
                return false
            }

            if (candidate is Player && candidate.gameMode !in setOf(GameMode.ADVENTURE, GameMode.SURVIVAL)) {
                return false
            }

            if (targets.isNotEmpty() && targets.none { it.matches(candidate) }) {
                return false
            }

            return ExternalAntigriefService.canInjure(player = shooter, victim = candidate)
        }

        private fun hasLineOfSight(from: Float3, to: Float3): Boolean {
            val offset = to - from
            val distance = length(offset)

            if (distance < MIN_LENGTH) {
                return true
            }

            return traceRayBlocks(
                world = arrow.world,
                start = arrow.location,
                direction = offset.normalize().toVector(),
                maxDistance = distance.toDouble(),
                includeFluids = false,
                ignorePassableBlocks = true
            ) == null
        }

        /**
         * Rotates the arrow's velocity towards the predicted intercept point by at most
         * [maxTurnRadians], leaving its speed untouched so drag and gravity behave as vanilla.
         */
        private fun steerTowards(arrowPosition: Float3, targetPosition: Float3, targetVelocity: Float3) {
            val velocity = arrow.velocity.toFloat3()
            val speed = length(velocity)

            if (speed < MIN_LENGTH) {
                return
            }

            val aimPoint = predictIntercept(arrowPosition, speed, targetPosition, targetVelocity)
            val currentDirection = velocity / speed
            val desiredDirection = (aimPoint - arrowPosition).normalize()

            val newDirection = rotateTowards(from = currentDirection, to = desiredDirection, maxRadians = maxTurnRadians) ?: return

            arrow.velocity = (newDirection * speed).toVector()
        }
    }

    private class TargetCandidate(
        val entity: LivingEntity,
        val position: Float3,
        val distanceSquared: Float,
        val headingAngle: Double
    )

    /**
     * How a homing arrow picks between valid targets.
     */
    enum class HomingTargetMode {
        /**
         * The target closest to the arrow.
         */
        CLOSEST_TO_ARROW,
        /**
         * The target closest to where the shooter is looking.
         */
        CLOSEST_TO_CROSSHAIR,
        /**
         * The target with the lowest health.
         */
        LOWEST_HEALTH,
        /**
         * The target with the highest health.
         */
        HIGHEST_HEALTH,
        /**
         * The target that comes first in the `targets` list.
         */
        ENTITY
    }

    /**
     * Compile data for homing.
     *
     * @property targets The entities the arrow may home in on. Empty means all entities.
     * @property targetMode How the arrow picks between targets.
     * @property liveMode Whether the arrow keeps switching to the target closest to the crosshair.
     */
    data class HomingCompileData(
        val targets: List<TestableEntity>,
        val targetMode: HomingTargetMode,
        val liveMode: Boolean
    )

    private fun angleBetween(first: Float3, second: Float3): Double = acos(dot(a = first, b = second).coerceIn(minimumValue = -1f, maximumValue = 1f)).toDouble()

    /**
     * Rotates unit vector [from] towards unit vector [to] by at most [maxRadians] along the
     * great circle between them. Returns null when they are directly opposite, as the
     * rotation plane is then undefined.
     */
    private fun rotateTowards(from: Float3, to: Float3, maxRadians: Float): Float3? {
        val angle = acos(dot(a = from, b = to).coerceIn(minimumValue = -1f, maximumValue = 1f))

        if (angle <= maxRadians) {
            return to
        }

        val sinAngle = sin(angle)

        if (sinAngle < MIN_TERM) {
            return null
        }

        val fromWeight = sin(angle - maxRadians) / sinAngle
        val toWeight = sin(maxRadians) / sinAngle

        return (from * fromWeight + to * toWeight).normalize()
    }

    /**
     * Solves for the point at which a projectile of constant [projectileSpeed] launched from
     * [shooterPosition] will intercept a target currently at [targetPosition] moving at
     * [targetVelocity] (all speeds and velocities in blocks per tick).
     *
     * Returns the predicted future position to aim at, or the target's current position
     * when no positive-time interception exists.
     *
     * Implementation notes:
     * - `val quadraticTerm = dot(targetVelocity, targetVelocity) - projectileSp...`: |relativePosition + targetVelocity * time| = projectileSpeed * time, as a quadratic in time.
     * - `if (abs(linearTerm) > MIN_TERM)`: Target and projectile speeds match, so the equation is linear.
     */
    private fun predictIntercept(
        shooterPosition: Float3,
        projectileSpeed: Float,
        targetPosition: Float3,
        targetVelocity: Float3
    ): Float3 {
        val relativePosition = targetPosition - shooterPosition

        val quadraticTerm = dot(targetVelocity, targetVelocity) - projectileSpeed * projectileSpeed
        val linearTerm = 2f * dot(a = relativePosition, b = targetVelocity)
        val constantTerm = dot(relativePosition, relativePosition)

        var interceptTime = -1f

        if (abs(quadraticTerm) < MIN_TERM) {
            if (abs(linearTerm) > MIN_TERM) {
                interceptTime = -constantTerm / linearTerm
            }
        } else {
            val discriminant = linearTerm * linearTerm - 4f * quadraticTerm * constantTerm

            if (discriminant >= 0f) {
                val discriminantRoot = sqrt(discriminant)
                val earlierTime = (-linearTerm - discriminantRoot) / (2f * quadraticTerm)
                val laterTime = (-linearTerm + discriminantRoot) / (2f * quadraticTerm)

                interceptTime = when {
                    earlierTime > 0f && laterTime > 0f -> min(a = earlierTime, b = laterTime)
                    earlierTime > 0f -> earlierTime
                    laterTime > 0f -> laterTime
                    else -> -1f
                }
            }
        }

        if (interceptTime <= 0f) {
            return targetPosition
        }

        return targetPosition + targetVelocity * interceptTime.coerceAtMost(MAX_LEAD_TICKS)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): HomingCompileData {
        val targets = config.getStrings("targets").map {
            Entities.lookup(it)
        }

        val rawMode = config.getStringOrNull("target_mode")
        val targetMode = if (rawMode == null) {
            HomingTargetMode.CLOSEST_TO_CROSSHAIR
        } else {
            enumValueOfOrNull<HomingTargetMode>(rawMode.uppercase().replace(oldChar = '-', newChar = '_').replace(oldChar = ' ', newChar = '_')) ?: run {
                context.log(
                    ConfigViolation(
                        param = "target_mode",
                        message = "Invalid target mode '$rawMode'! Valid modes: ${HomingTargetMode.entries.joinToString { it.name.lowercase() }}"
                    )
                )
                HomingTargetMode.CLOSEST_TO_CROSSHAIR
            }
        }

        if (targetMode == HomingTargetMode.ENTITY && targets.isEmpty()) {
            context.log(
                ConfigViolation(
                    param = "targets",
                    message = "The entity target mode requires a list of targets in priority order!"
                )
            )
        }

        val liveMode = config.getBoolOrNull("live_mode") == true

        if (liveMode && targetMode != HomingTargetMode.CLOSEST_TO_CROSSHAIR) {
            context.log(
                ConfigWarning(
                    param = "live_mode",
                    message = "live_mode only applies to the closest_to_crosshair target mode and will be ignored."
                )
            )
        }

        return HomingCompileData(targets, targetMode, liveMode)
    }

    private fun traceRayBlocks(
        world: World,
        start: Location,
        direction: Vector,
        maxDistance: Double,
        includeFluids: Boolean,
        ignorePassableBlocks: Boolean
    ): RayTraceResult? = world.rayTraceBlocks(
        start,
        direction,
        maxDistance,
        fluidCollisionModeOf(includeFluids),
        ignorePassableBlocks
    )
}
