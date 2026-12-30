package wiki.ecohub.modules.effectssystem.internal.effect.animation

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.game.particle.Particles
import wiki.ecohub.game.particle.SpawnableParticle
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.math.toLocation
import wiki.ecohub.math.xz
import wiki.ecohub.modules.particles.shape.ParticleShapeBlock
import wiki.ecohub.modules.particles.shape.ParticleShapes
import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Plays a particle animation at the trigger location over time using a named animation pattern.
 *
 * Reads `particle`, `animation`, `particle-amount`, `entity`, `use-eye-location` and `particle_args`.
 */
@RequiresModule("particles")
object EffectParticleAnimation : Effect<ParticleShapeBlock<*>?>("particle_animation") {
    override val description = "Plays a particle animation at the trigger location over time using a named animation pattern."
    override val categories = setOf("visual")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "particle",
            message = "You must specify the particle!",
            description = "The particle type to spawn during the animation.",
            type = ArgType.STRING,
            example = "flame"
        )
        require(name = "animation", message = "You must specify a valid animation!", getter = Config::getString) {
            ParticleShapes[it] != null
        }
        describe(
            "animation",
            description = "The animation pattern to use (e.g. circle, helix).",
            type = ArgType.STRING,
            choices = listOf(
                "circle",
                "double_helix",
                "ground_spiral",
                "helix",
                "trace",
                "twirl",
                "wing_tips",
                "projectile_trail"
            )
        )

        inherit("particle_args") { ParticleShapes[it.getString("animation")] }
        describeInherit(
            subsection = "particle_args",
            description = "The shape arguments for the chosen animation. The accepted keys depend on the " +
                    "animation — see its own documentation. Every animation additionally accepts an " +
                    "optional tick-multiplier, the number of animation steps to advance per tick."
        )
        optional(
            "particle-amount",
            description = "The number of particles to spawn per animation point per tick. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1"
        )
        optional(
            "entity",
            description = "The entity to anchor the animation to.",
            type = ArgType.STRING,
            default = "player",
            choices = listOf("player", "victim", "projectile")
        )
        optional(
            "use-eye-location",
            description = "Whether to use the entity's eye location instead of their feet.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: ParticleShapeBlock<*>?): Boolean {
        val animation = createAnimation(config, data, compileData ?: return false) ?: return false
        val context = if (Platform.current.isFolia) plugin.scheduler.onEntity(animation.entity) else plugin.scheduler.async()

        context.runTimer({ task ->
            if (animation.isFinishedAfterTick()) {
                task.cancel()
            }
        }, 1, 1)

        return true
    }

    private fun createAnimation(config: Config, data: TriggerData, shape: ParticleShapeBlock<*>): Animation? {
        val location = data.location ?: return null
        val player = data.player ?: return null

        val entity = when (config.getFormattedString("entity", data).lowercase()) {
            "victim" -> data.victim
            "projectile" -> data.projectile
            else -> player
        } ?: return null

        val world = location.world ?: return null
        val particle = Particles.lookup(config.getFormattedString("particle", data))

        return Animation(config, data, shape, entity, player, location, world, particle)
    }

    private class Animation(
        private val config: Config,
        private val data: TriggerData,
        private val shape: ParticleShapeBlock<*>,
        val entity: Entity,
        private val player: Player,
        private val location: Location,
        private val world: World,
        private val particle: SpawnableParticle
    ) {
        private val args = config.getSubsection("particle_args")

        @Volatile
        private var tick = 0

        /** Spawn one tick of particles, and get if the shape is done. */
        fun isFinishedAfterTick(): Boolean {
            val entityVector = if (config.getBool("use-eye-location") && entity is LivingEntity) {
                entity.eyeLocation.toFloat3()
            } else {
                entity.location.toFloat3()
            }

            val direction = entity.location.direction.toFloat3()
            val locationVector = location.toFloat3()
            val currentTick = tick

            val vectors = shapeTicks(currentTick).flatMap { shapeTick ->
                shape.getParticleLocations(
                    shapeTick,
                    entityVector.copy(),
                    direction.xz.copy(),
                    locationVector.copy(),
                    player,
                    direction.copy()
                )
            }

            val amount = config.getIntFromExpression("particle-amount", data)
            for (vector in vectors) {
                particle.spawn(vector.toLocation(world), amount)
            }

            tick = currentTick + 1

            return vectors.any { vector ->
                shape.shouldStopTicking(
                    currentTick,
                    entityLocation = entityVector.copy(),
                    entityDirection = direction.xz.copy(),
                    location = locationVector.copy(),
                    lastLocation = vector,
                    player,
                    entity
                )
            }
        }

        private fun shapeTicks(currentTick: Int): IntRange {
            if (!args.has("tick-multiplier")) {
                return currentTick..currentTick
            }

            val multiplier = args.getIntFromExpression("tick-multiplier", data)

            return currentTick * multiplier until (currentTick + 1) * multiplier
        }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): ParticleShapeBlock<*>? {
        return ParticleShapes.compile(
            config,
            context
        )
    }
}
