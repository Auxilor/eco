package wiki.ecohub.ui.display.experiencebar

import org.bukkit.entity.Player

/**
 * Decides what the vanilla experience bar shows for a player.
 *
 * Called on the player's own thread every few ticks, so it should be cheap.
 */
fun interface ExperienceBarProvider {
    /**
     * Render the experience bar for a player.
     *
     * @param player The player.
     * @return The display, or null if the bar is not active for the player.
     */
    fun render(player: Player): ExperienceBarDisplay?
}
