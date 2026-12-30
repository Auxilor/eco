package wiki.ecohub.modules.effectssystem.external.spigot.impl

import org.bukkit.GameMode
import org.bukkit.Material
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.ChanceMultiplierEffect

/**
 * Effect `elytra_boost_save_chance`.
 *
 * Gives a percentage chance that a firework used for an elytra boost will not be consumed.
 */
object EffectElytraBoostSaveChanceSpigot : ChanceMultiplierEffect("elytra_boost_save_chance") {
    override val description = "Gives a percentage chance that a firework used for an elytra boost will not be consumed."
    override val categories = setOf("movement")
    override val additionalInfo = listOf("On Spigot, a saved firework is given back on the next tick.")

    /**
     * Gives back the firework one tick after a gliding player uses it to boost, when the chance passes.
     *
     * Drops the firework at the player if the inventory is full.
     *
     * A firework used on a block launches from it rather than boosting.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handle(event: PlayerInteractEvent) {
        if (event.action != Action.RIGHT_CLICK_AIR || event.useItemInHand() == Event.Result.DENY) {
            return
        }

        val player = event.player
        val firework = event.item?.takeIf { it.type == Material.FIREWORK_ROCKET } ?: return
        if (!player.isGliding || player.gameMode == GameMode.CREATIVE) {
            return
        }

        if (!passesChance(player.toDispatcher())) {
            return
        }

        val saved = firework.clone().apply { amount = 1 }
        plugin.scheduler.onEntity(player).runLater(1) {
            player.inventory.addItem(saved).values.forEach { player.world.dropItem(player.location, it) }
        }
    }
}
