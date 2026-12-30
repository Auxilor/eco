package wiki.ecohub.modules.menus.view

import org.bukkit.entity.Player
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.view.builder.InventoryViewBuilder

/**
 * Server-software-agnostic wrapper around [InventoryViewBuilder].
 *
 * Bukkit's own builders take the view title in a type that differs between server
 * implementations - Spigot takes a legacy [String], Paper takes an Adventure
 * `Component` - so code compiled against one fails at runtime on the other.
 * This builder takes a legacy-formatted string on every platform and converts it
 * to whatever the running server expects.
 *
 * @param V The type of view created by this builder.
 * @see ViewBuilders
 */
interface ViewBuilder<V : InventoryView> {
    /**
     * Set the title of the view.
     *
     * @param title The title, legacy-formatted (e.g. `"&8Trades"`), or null for the default title.
     * @return This builder.
     */
    fun title(title: String?): ViewBuilder<V>

    /**
     * Build the view.
     *
     * Building does not show the view to the player; pass it to
     * [Player.openInventory] to do that, or use [open].
     *
     * @param player The player to build the view for.
     * @return The view.
     */
    fun build(player: Player): V

    /**
     * Build the view and open it for the player.
     *
     * @param player The player to open the view for.
     * @return The view that was opened.
     */
    fun open(player: Player): V {
        val view = this.build(player)
        player.openInventory(view)
        return view
    }

    /**
     * Make a copy of this builder.
     *
     * @return The copy.
     */
    fun copy(): ViewBuilder<V>
}
