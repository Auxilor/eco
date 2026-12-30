package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.FoodLevelChangeEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the player's hunger level is at or below the given amount.
 *
 * Registered as the `below_hunger` condition. Reads `hunger`.
 */
object ConditionBelowHunger : Condition<NoCompileData>("below_hunger") {
    override val description = "Passes when the player's hunger level is at or below the given amount."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "hunger",
            message = "You must specify the hunger level!",
            description = "The maximum hunger level (0-20).",
            type = ArgType.EXPRESSION,
            example = "6 + %level% * 0.5"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.foodLevel <= config.getDoubleFromExpression("hunger", player)
    }

    /**
     * Re-evaluates the affected entity's effects when [FoodLevelChangeEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: FoodLevelChangeEvent) {
        event.entity.toDispatcher().updateEffects()
    }
}
