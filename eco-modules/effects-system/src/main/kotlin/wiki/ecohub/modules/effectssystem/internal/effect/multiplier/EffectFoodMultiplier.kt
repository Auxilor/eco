package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.FoodLevelChangeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect
import kotlin.math.ceil

/**
 * Multiplies the amount of food level gained when the player eats.
 *
 * Reads `multiplier`.
 */
object EffectFoodMultiplier : MultiplierEffect("food_multiplier") {
    override val description = "Multiplies the amount of food level gained when the player eats."
    override val categories = setOf("player")

    /**
     * Multiplies food level gained by the multiplier, rounded up.
     *
     * @param event The food level change event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: FoodLevelChangeEvent) {
        val player = event.entity as? Player ?: return

        val diff = event.foodLevel - player.foodLevel

        if (diff <= 0) {
            return
        }

        event.foodLevel = player.foodLevel + ceil(getMultiplier(player.toDispatcher()) * diff).toInt()
    }
}
