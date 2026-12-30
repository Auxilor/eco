package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import wiki.ecohub.rules.RequiresModule
import org.bukkit.event.EventHandler
import wiki.ecohub.core.event.ShopSellEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Multiplies the sell price of items when the player sells through a shop.
 *
 * Reads `multiplier`.
 */
@RequiresModule("shops")
object EffectSellMultiplier : MultiplierEffect("sell_multiplier") {
    override val description = "Multiplies the sell price of items when the player sells through a shop."
    override val categories = setOf("economy")

    /**
     * Multiplies the shop sell multiplier by the player's multiplier.
     *
     * @param event The shop sell event.
     */
    @EventHandler
    fun handle(event: ShopSellEvent) {
        event.multiplier *= getMultiplier(event.player.toDispatcher())
    }
}
