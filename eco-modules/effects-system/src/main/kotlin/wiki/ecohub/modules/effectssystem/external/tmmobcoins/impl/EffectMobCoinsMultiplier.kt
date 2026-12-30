package wiki.ecohub.modules.effectssystem.external.tmmobcoins.impl

import net.devtm.tmmobcoins.API.MobCoinReceiveEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Effect `mob_coins_multiplier`.
 *
 * Multiplies TMMobCoins earned from mob kills while the holder is active.
 */
object EffectMobCoinsMultiplier : MultiplierEffect("mob_coins_multiplier") {
    override val description = "Multiplies TMMobCoins earned from mob kills while the holder is active."
    override val categories = setOf("economy")

    /**
     * Applies the active multiplier to [MobCoinReceiveEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: MobCoinReceiveEvent) {
        val player = event.player

        event.setDropAmount(event.obtainedAmount * getMultiplier(player.toDispatcher()))
    }
}
