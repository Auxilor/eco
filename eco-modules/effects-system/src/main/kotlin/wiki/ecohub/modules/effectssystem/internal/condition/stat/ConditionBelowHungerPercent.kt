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

private const val PERCENT = 100
private const val MAX_FOOD_LEVEL = 20.0

/**
 * Passes when the player's hunger level is at or below the given percentage.
 *
 * Registered as the `below_hunger_percent` condition. Reads `percent`.
 */
object ConditionBelowHungerPercent : Condition<NoCompileData>("below_hunger_percent") {
    override val description = "Passes when the player's hunger level is at or below the given percentage."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "percent",
            message = "You must specify the hunger percentage!",
            description = "The maximum hunger percentage (0–100).",
            type = ArgType.EXPRESSION,
            example = "25 + %level% * 0.5"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.foodLevel / MAX_FOOD_LEVEL <= config.getDoubleFromExpression("percent", player) / PERCENT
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
