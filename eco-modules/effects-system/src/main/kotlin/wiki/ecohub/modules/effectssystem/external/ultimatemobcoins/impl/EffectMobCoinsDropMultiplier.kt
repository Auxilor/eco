package wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl

import nl.chimpgamer.ultimatemobcoins.paper.UltimateMobCoinsPlugin
import nl.chimpgamer.ultimatemobcoins.paper.events.MobCoinDropEvent
import nl.chimpgamer.ultimatemobcoins.paper.events.MobCoinsReceiveEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.plugin.java.JavaPlugin
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Effect `mob_coins_drop_multiplier`.
 *
 * Multiplies the amount of UltimateMobCoins received from mob kills while the holder is active.
 */
object EffectMobCoinsDropMultiplier : MultiplierEffect("mob_coins_drop_multiplier") {
    override val description = "Multiplies the amount of UltimateMobCoins received from mob kills while the holder is active."
    override val categories = setOf("economy")

    /**
     * Applies the active multiplier to coins that are dropped as an item.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: MobCoinDropEvent) {
        val multiplier = getMultiplier(event.player.toDispatcher())

        event.amount = event.amount.multiply(multiplier.toBigDecimal())
    }

    /**
     * Applies the active multiplier to coins that are picked up automatically.
     *
     * UltimateMobCoins pays these without reading the amount of any event, so the difference is paid separately.
     * It reads and writes the balance without a lock, so paying at the same time could lose one of the two payments.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    fun handle(event: MobCoinsReceiveEvent) {
        val multiplier = getMultiplier(event.player.toDispatcher())
        val extra = event.amount.multiply((multiplier - 1).toBigDecimal())
        val users = JavaPlugin.getPlugin(UltimateMobCoinsPlugin::class.java).userManager

        plugin.scheduler.atLocation(event.player.location).runLater(1) {
            when (extra.signum()) {
                1 -> users.depositCoinsAsync(event.user, extra)
                -1 -> users.withdrawCoinsAsync(event.user, extra.negate())
            }
        }
    }
}
