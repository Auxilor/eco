package wiki.ecohub.modules.effectssystem.internal.effect.control.holder

import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.HolderChange
import wiki.ecohub.rules.holder.HolderPolling
import wiki.ecohub.rules.holder.HolderProvider
import wiki.ecohub.rules.holder.HolderTemplate
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.invalidateNear
import wiki.ecohub.rules.holder.nest
import wiki.ecohub.rules.holder.registerHolderProvider
import java.util.Objects
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Permanently applies a set of effects and conditions to all nearby entities within a radius while the
 * holder is active.
 *
 * Reads `effects`, `radius`, `apply-to-self` and `conditions`.
 */
object EffectAddPermanentHolderInRadius : Effect<HolderTemplate>("add_permanent_holder_in_radius") {
    override val description = "Permanently applies a set of effects and conditions to all nearby entities within a radius while the holder is active."
    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "effects",
            message = "You must specify the effects!",
            description = "The effects to apply to nearby entities.",
            type = ArgType.EFFECT_LIST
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
            description = "Whether to also apply the effects to the holder owner.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "conditions",
            description = "The conditions the holder requires to be active.",
            type = ArgType.CONDITION_LIST
        )
    }

    private val holders = ConcurrentHashMap.newKeySet<PermanentNearbyHolder>()

    // Invalidated near a holder on a real enable or disable; polling covers movement.
    private val provider = object : HolderProvider {
        override val id = "libreforge:add_permanent_holder_in_radius"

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

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: HolderTemplate
    ) {
        val radius = config.getDoubleFromExpression("radius", dispatcher.get())
        val applyToSelf = config.getBool("apply-to-self")

        val nearbyHolder = PermanentNearbyHolder(
            compileData.toHolder(identifiers.key).nest(holder),
            radius,
            dispatcher.uuid,
            applyToSelf
        )

        holders += nearbyHolder
        provider.invalidateNear(nearbyHolder.holder, nearbyHolder.owner, dispatcher.location, radius)
    }

    /**
     * Implementation notes:
     * - `existing.radius = config.getDoubleFromExpression("radius", dispatcher....`: Update in place, without touching the holder set; movement is picked up by polling.
     */
    override fun onReload(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        previous: ProvidedHolder,
        current: ProvidedHolder,
        compileData: HolderTemplate
    ) {
        val existing = holders.firstOrNull { it.isFor(dispatcher.uuid, identifiers.key) }

        if (existing == null) {
            onEnable(dispatcher, config, identifiers, current, compileData)
            return
        }

        existing.radius = config.getDoubleFromExpression("radius", dispatcher.get())
        existing.applyToSelf = config.getBool("apply-to-self")
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val existing = holders.firstOrNull { it.isFor(dispatcher.uuid, identifiers.key) } ?: return
        holders -= existing

        val location = Bukkit.getServer().getPlayer(existing.owner)?.location
        provider.invalidateNear(existing.holder, existing.owner, location, existing.radius)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): HolderTemplate {
        val effects = Effects.compile(
            config.getSubsections("effects"),
            context.with("add_permanent_holder_in_radius effects")
        )

        val conditions = Conditions.compile(
            config.getSubsections("conditions"),
            context.with("add_permanent_holder_in_radius conditions")
        )

        return HolderTemplate(
            effects,
            conditions
        )
    }

    private class PermanentNearbyHolder(
        val holder: Holder,
        @Volatile var radius: Double,
        val owner: UUID,
        @Volatile var applyToSelf: Boolean
    ) {
        fun canApplyTo(dispatcher: Dispatcher<*>): Boolean {
            val dispatcherLocation = dispatcher.location ?: return false
            val location = Bukkit.getServer().getPlayer(owner)?.location ?: return false

            if (location.world != dispatcherLocation.world) {
                return false
            }

            if (dispatcher.uuid == owner && !applyToSelf) {
                return false
            }

            if (dispatcherLocation.toVector().distanceSquared(location.toVector()) > radius * radius) {
                return false
            }

            return true
        }

        fun isFor(owner: UUID, key: NamespacedKey): Boolean =
            this.owner == owner && this.holder.id == key

        override fun equals(other: Any?): Boolean {
            if (other !is PermanentNearbyHolder) {
                return false
            }

            return this.isFor(other.owner, other.holder.id)
        }

        override fun hashCode(): Int = Objects.hash(this.owner, this.holder.id)
    }
}
