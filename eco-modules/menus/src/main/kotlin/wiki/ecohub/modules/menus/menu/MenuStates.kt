package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.page.Page

/**
 * The state each player has in a menu.
 */
interface MenuStates {
    /**
     * Set state for a player.
     *
     * Implementation notes:
     * - `)`: Blank method for backwards compatibility.
     *
     * @param player The player.
     * @param key    The key.
     * @param value  The state.
     */
    fun setState(
        player: Player,
        key: String,
        value: Any?
    ) {
    }

    /**
     * Add state for a player.
     *
     * @param player The player.
     * @param key    The key.
     * @param value  The state.
     */
    @Deprecated("Poorly named, use setState(Player, String, Object) instead.")
    fun addState(
        player: Player,
        key: String,
        value: Any?
    ) {
        this.setState(player, key, value)
    }

    /**
     * Remove state for a player.
     *
     * @param player The player.
     * @param key    The key.
     */
    fun removeState(
        player: Player,
        key: String
    )

    /**
     * Clear state for a player.
     *
     * @param player The player.
     */
    fun clearState(player: Player)

    /**
     * Get state for a player.
     *
     * @param T      The type of state.
     * @param player The player.
     * @param key    The key.
     * @return The value, or null if no state is set for the key.
     */
    fun <T : Any> getState(
        player: Player,
        key: String
    ): T?

    /**
     * Get state for a player.
     *
     * @param player The player.
     * @return The state.
     */
    fun getState(player: Player): Map<String, Any?>

    /**
     * Get the current page a player is on.
     *
     * @param player The player.
     * @return The page, or 1 if the player is not on a page.
     */
    fun getPage(player: Player): Int = this.getState<Int>(player, Page.PAGE_KEY) ?: 1

    /**
     * Get the max page for a player.
     *
     * @param player The player.
     * @return The max page, or [Int.MAX_VALUE] if no max page has been set.
     */
    fun getMaxPage(player: Player): Int = this.getState<Int>(player, Page.MAX_PAGE_KEY) ?: Int.MAX_VALUE
}
