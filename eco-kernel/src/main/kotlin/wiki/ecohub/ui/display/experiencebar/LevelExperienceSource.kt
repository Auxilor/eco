package wiki.ecohub.ui.display.experiencebar

import org.bukkit.entity.Player

/**
 * Where a [LevelExperienceBar] gets its levels from, such as skills, jobs or pets.
 */
interface LevelExperienceSource {
    /**
     * The key in the `exp-bar` config section that holds the only ID to show, or null if the
     * plugin has no such option.
     */
    val fixedKey: String?

    /**
     * If the ID a player last gained experience in should be saved in their profile.
     */
    val isLastRemembered: Boolean

    /**
     * If something with an ID is currently loaded.
     *
     * @param id The ID.
     * @return If it is loaded.
     */
    fun exists(id: String): Boolean

    /**
     * Get what the bar shows for a loaded ID.
     *
     * @param player The player.
     * @param id     The ID.
     * @return The display, or null if it must not show for the player now.
     */
    fun display(player: Player, id: String): ExperienceBarDisplay?

    /**
     * Get the ID to show in permanent mode, when the config has no fixed ID.
     *
     * @param player     The player.
     * @param lastGained The ID the player last gained experience in, or null if there is none or
     *                   it is not saved.
     * @return The ID, or null to show real experience.
     */
    fun permanentId(player: Player, lastGained: String?): String? = lastGained
}
