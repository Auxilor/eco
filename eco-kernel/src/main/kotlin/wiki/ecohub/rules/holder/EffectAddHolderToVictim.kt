package wiki.ecohub.rules.holder

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The `add_holder_to_victim` effect.
 *
 * Gives the victim a temporary holder with `effects` and `conditions` for `duration` ticks. Cleared
 * when the player quits or the entity dies.
 */
object EffectAddHolderToVictim : Effect<HolderTemplate>("add_holder_to_victim") {
    override val description = "Temporarily applies a set of effects and conditions to the victim for a given duration."
    override val categories = setOf("meta")
    override val additionalInfo = listOf("Mobs need entity holders enabled in eco's config.yml.")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override val arguments = arguments {
        require(
            name = "effects",
            message = "You must specify the effects!",
            description = "The effects to apply temporarily to the victim.",
            type = ArgType.EFFECT_LIST
        )
        require(
            name = "duration",
            message = "You must specify the duration (in ticks)!",
            description = "How long to apply the holder, in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        optional(
            "conditions",
            description = "The conditions the holder requires to be active.",
            type = ArgType.CONDITION_LIST
        )
    }

    private val holders = ConcurrentHashMap<UUID, MutableList<Holder>>()

    // Eco knows exactly when these change, so the provider is never polled.
    private val provider = object : HolderProvider {
        override val id = "libreforge:add_holder_to_victim"

        override val invalidatedBy = emptySet<HolderChange>()

        override fun maxAge(dispatcher: Dispatcher<*>): Int? = null

        override fun provide(dispatcher: Dispatcher<*>) =
            holders[dispatcher.uuid].orEmpty().map { h -> SimpleProvidedHolder(h) }
    }

    init {
        registerHolderProvider(provider)
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: HolderTemplate): Boolean {
        val victim = data.victim ?: return false

        val duration = config.getIntFromExpression("duration", data).coerceAtLeast(1)
        val holder = compileData.toHolder().nest(data.holder)

        holders.compute(victim.uniqueId) { _, existing ->
            (existing ?: CopyOnWriteArrayList()).apply { add(holder) }
        }
        victim.toDispatcher().invalidate(provider)

        plugin.scheduler.global().runLater(duration.toLong()) {
            holders.computeIfPresent(victim.uniqueId) { _, existing ->
                existing.remove(holder)
                existing.takeIf { it.isNotEmpty() }
            }
            victim.toDispatcher().invalidate(provider)
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): HolderTemplate {
        val effects = Effects.compile(
            config.getSubsections("effects"),
            context.with("add_holder_to_victim effects")
        )

        val conditions = Conditions.compile(
            config.getSubsections("conditions"),
            context.with("add_holder_to_victim conditions")
        )

        return HolderTemplate(
            effects,
            conditions
        )
    }

    /**
     * Get the temporary holders given to each entity.
     *
     * @return The holders, by entity UUID.
     */
    fun getHolders(): Map<UUID, List<Holder>> = holders

    /**
     * Clear the player's temporary holders when they quit.
     *
     * @param event The event.
     */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        holders -= event.player.uniqueId
    }

    /**
     * Clear a mob's temporary holders when it dies.
     *
     * @param event The event.
     */
    @EventHandler
    fun onEntityDeath(event: EntityDeathEvent) {
        if (event.entity is Player) return
        holders.remove(event.entity.uniqueId)
    }
}
