package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.entity.FoodLevelChangeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.MultiplierEffect
import kotlin.math.ceil

/**
 * Multiplies the rate at which the player loses hunger.
 *
 * Reads `multiplier`.
 */
object EffectHungerMultiplier : MultiplierEffect("hunger_multiplier") {
    override val description = "Multiplies the rate at which the player loses hunger."
    override val categories = setOf("player")

    /**
     * Scales hunger loss by the multiplier.
     *
     * Below 1, the loss is cancelled at random with a chance of one minus the multiplier. At 1 or above,
     * the loss is multiplied and rounded up.
     *
     * @param event The food level change event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: FoodLevelChangeEvent) {
        val entity = event.entity

        val diff = event.foodLevel - entity.foodLevel

        if (diff >= 0) {
            return
        }

        val multiplier = getMultiplier(entity.toDispatcher())

        if (multiplier < 1) {
            if (NumberUtils.randFloat(min = 0.0, max = 1.0) > multiplier) {
                event.isCancelled = true
            }
        } else {
            event.foodLevel = entity.foodLevel + ceil(diff * getMultiplier(entity.toDispatcher())).toInt()
        }
    }
}
