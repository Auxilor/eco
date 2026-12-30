package wiki.ecohub.game.item

import net.kyori.adventure.text.Component

/**
 * Reads and writes the name and lore of an item quickly.
 */
interface FastItemText {
    /**
     * Set the item lore, as legacy strings.
     *
     * @param lore The lore, null to remove the lore.
     */
    fun setLore(lore: List<String>?)

    /**
     * Set the item lore, as components.
     *
     * @param lore The lore, null to remove the lore.
     */
    fun setLoreComponents(lore: List<Component>?)

    /**
     * Get the item lore, as legacy strings.
     *
     * @return The lore, empty if the item has no lore.
     */
    fun getLore(): List<String>

    /**
     * Get the item lore, as components.
     *
     * @return The lore, empty if the item has no lore.
     */
    fun getLoreComponents(): List<Component>

    /**
     * Set the item name.
     *
     * @param name The name, null to remove the name.
     */
    fun setDisplayName(name: Component?)

    /**
     * Set the item name.
     *
     * @param name The name, null to remove the name.
     */
    fun setDisplayName(name: String?)

    /**
     * Get the item display name, as a component.
     *
     * @return The display name, falling back to the item's default name if none is set.
     */
    fun getDisplayNameComponent(): Component

    /**
     * Get the item display name, as a legacy string.
     *
     * @return The display name, falling back to the item's default name if none is set.
     */
    fun getDisplayName(): String
}
