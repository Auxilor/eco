package wiki.ecohub.ui.display

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ui.display.lore.DisplayLore
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * Everything a display module needs to display an item.
 *
 * Changes to anything other than lore are made on [getItemStack] directly, and are
 * reverted exactly when the item comes back from the client.
 */
interface DisplayContext {
    /**
     * The item being displayed. This is the copy sent to the client.
     *
     * @return The item.
     */
    fun getItemStack(): ItemStack

    /**
     * The player the item is displayed for.
     *
     * @return The player, or null for no player context.
     */
    fun getPlayer(): Player?

    /**
     * The display properties.
     *
     * @return The properties.
     */
    fun getProperties(): DisplayProperties

    /**
     * The varargs this module generated for the item.
     *
     * @return The varargs.
     */
    fun getVarArgs(): Array<Any>

    /**
     * A placeholder context for the player and item.
     *
     * @return The context.
     */
    fun getPlaceholderContext(): PlaceholderContext

    /**
     * The lore.
     *
     * @return The lore.
     */
    fun getLore(): DisplayLore
}
