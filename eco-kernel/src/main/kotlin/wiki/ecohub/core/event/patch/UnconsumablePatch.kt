package wiki.ecohub.core.event.patch

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerItemConsumeEvent
import wiki.ecohub.game.item.lookup.ItemArgParsers

/**
 * Stops players eating or drinking items marked as unconsumable.
 */
object UnconsumablePatch : Listener {
    /**
     * Cancel consuming an unconsumable item.
     *
     * @param event The event.
     */
    @EventHandler
    fun onConsume(event: PlayerItemConsumeEvent) {
        if (!ItemArgParsers.unconsumable.test(event.item)) return
        event.isCancelled = true
    }
}
