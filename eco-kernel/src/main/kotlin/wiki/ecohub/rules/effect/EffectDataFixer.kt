package wiki.ecohub.rules.effect

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.removeEcoAttributeModifiers
import wiki.ecohub.rules.holder.HolderStates
import wiki.ecohub.rules.trigger.TriggerLeave

/**
 * Tracks players on join and untracks them on quit, also clearing leftover attribute modifiers.
 */
object EffectDataFixer : Listener {
    /**
     * Implementation notes:
     * - `TriggerLeave.dispatchLeave(player)`: Fires leave while the player's effects are still active.
     * - `HolderStates.untrackPlayer(player)`: Disables every active effect with the provided holder it was enabled with.
     * - `player.fixAttributes()`: Extra fix for pre-4.2.3
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun clearOnQuit(event: PlayerQuitEvent) {
        val player = event.player

        try {
            TriggerLeave.dispatchLeave(player)
        } finally {
            HolderStates.untrackPlayer(player)

            player.fixAttributes()
        }
    }

    /**
     * Implementation notes:
     * - `player.fixAttributes()`: Extra fix for pre-4.2.3
     * - `HolderStates.trackPlayer(player)`: Effects are enabled in the next flush.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun scanOnJoin(event: PlayerJoinEvent) {
        val player = event.player

        player.fixAttributes()

        HolderStates.trackPlayer(player)
    }

    private fun Player.fixAttributes() {
        this.removeEcoAttributeModifiers()

        val maxHealth = this.getAttributeValue("minecraft:max_health") ?: 0.0
        if (this.health > maxHealth) {
            this.health = maxHealth
        }
    }
}
