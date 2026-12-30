package wiki.ecohub.modules.effectssystem.internal.effect.control.holder

import org.bukkit.Location
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.HolderChange
import wiki.ecohub.rules.holder.HolderPolling
import wiki.ecohub.rules.holder.HolderProvider
import wiki.ecohub.rules.holder.HolderTemplate
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder
import wiki.ecohub.rules.holder.invalidateNear
import wiki.ecohub.rules.holder.nest
import wiki.ecohub.rules.holder.registerHolderProvider
import wiki.ecohub.rules.trigger.TriggerData
import java.util.Objects
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Temporarily applies a set of effects and conditions to all nearby entities within a radius.
 *
 * Reads `effects`, `duration`, `radius`, `apply-to-self` and `conditions`.
 */
object EffectAddHolderInRadius : Effect<HolderTemplate>("add_holder_in_radius") {
    override val description = "Temporarily applies a set of effects and conditions to all nearby entities within a radius."
    override val categories = setOf("meta")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "effects",
            message = "You must specify the effects!",
            description = "The effects to apply temporarily to nearby entities.",
            type = ArgType.EFFECT_LIST
        )
        require(
            name = "duration",
            message = "You must specify the duration (in ticks)!",
            description = "How long to apply the holder, in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius to apply effects within. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        optional(
            "apply-to-self",
            description = "Whether to also apply the effects to the dispatcher.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "conditions",
            description = "The conditions the holder requires to be active.",
            type = ArgType.CONDITION_LIST
        )
    }

    private val holders = ConcurrentHashMap.newKeySet<NearbyHolder>()

    // Invalidated near a holder when it is added or expires; polling covers movement.
    private val provider = object : HolderProvider {
        override val id = "libreforge:add_holder_in_radius"

        override val invalidatedBy = emptySet<HolderChange>()

        override fun maxAge(dispatcher: Dispatcher<*>): Int = HolderPolling.conditionMaxAge(dispatcher)

        override fun provide(dispatcher: Dispatcher<*>): Collection<ProvidedHolder> {
            if (holders.isEmpty()) return emptyList()

            return holders.filter { it.canApplyTo(dispatcher) }
                .map { SimpleProvidedHolder(it.holder) }
        }
    }

    init {
        registerHolderProvider(provider)
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: HolderTemplate): Boolean {
        val dispatcher = data.dispatcher
        val location = dispatcher.location ?: return false

        val radius = config.getDoubleFromExpression("radius", data)
        val duration = config.getIntFromExpression("duration", data).coerceAtLeast(1)
        val applyToSelf = config.getBool("apply-to-self")

        val holder = NearbyHolder(
            compileData.toHolder().nest(data.holder),
            location,
            radius,
            dispatcher.uuid,
            applyToSelf
        )

        holders += holder
        provider.invalidateNear(holder.holder, holder.uuid, holder.location, holder.radius)

        plugin.scheduler.global().runLater(duration.toLong()) {
            holders -= holder
            provider.invalidateNear(holder.holder, holder.uuid, holder.location, holder.radius)
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): HolderTemplate {
        val effects = Effects.compile(
            config.getSubsections("effects"),
            context.with("add_holder_in_radius effects")
        )

        val conditions = Conditions.compile(
            config.getSubsections("conditions"),
            context.with("add_holder_in_radius conditions")
        )

        return HolderTemplate(
            effects,
            conditions
        )
    }

    private data class NearbyHolder(
        val holder: Holder,
        val location: Location,
        val radius: Double,
        val uuid: UUID,
        val applyToSelf: Boolean
    ) {
        fun canApplyTo(dispatcher: Dispatcher<*>): Boolean {
            val otherLocation = dispatcher.location ?: return false

            if (location.world != otherLocation.world) {
                return false
            }

            if (dispatcher.uuid == uuid && !applyToSelf) {
                return false
            }

            if (location.toVector().distanceSquared(otherLocation.toVector()) > radius * radius) {
                return false
            }

            return true
        }

        override fun equals(other: Any?): Boolean {
            if (other !is NearbyHolder) {
                return false
            }

            return this.holder.id == other.holder.id &&
                    this.location == other.location
        }

        override fun hashCode(): Int = Objects.hash(this.holder.id, this.location)
    }
}
