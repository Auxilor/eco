package wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl

import nl.chimpgamer.ultimatemobcoins.paper.events.PrepareMobCoinDropEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Effect `mob_coins_chance_multiplier`.
 *
 * Multiplies the drop chance for UltimateMobCoins while the holder is active.
 */
object EffectMobCoinsChanceMultiplier : MultiplierEffect("mob_coins_chance_multiplier") {
    override val description = "Multiplies the drop chance for UltimateMobCoins while the holder is active."
    override val categories = setOf("economy")

    /**
     * Applies the active multiplier to [PrepareMobCoinDropEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PrepareMobCoinDropEvent) {
        val player = event.player

        event.mobCoin.dropChance *= getMultiplier(player.toDispatcher())
    }
}
