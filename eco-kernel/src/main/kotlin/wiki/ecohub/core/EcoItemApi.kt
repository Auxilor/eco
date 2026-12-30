package wiki.ecohub.core

import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.component.ItemComponentResult
import wiki.ecohub.game.item.lookup.TestableItem

/**
 * Reads and writes the data on items.
 */
interface EcoItemApi {
    /**
     * Create a FastItemStack.
     *
     * @param itemStack The base ItemStack.
     * @return The FastItemStack.
     */
    fun createFastItemStack(itemStack: ItemStack): FastItemStack

    /**
     * Get item from SNBT.
     *
     * @param snbt The NBT string.
     * @return The ItemStack, or null if invalid.
     */
    fun fromSNBT(snbt: String): ItemStack?

    /**
     * Convert item to SNBT.
     *
     * @param itemStack The item.
     * @return The NBT string.
     */
    fun toSNBT(itemStack: ItemStack): String

    /**
     * Make TestableItem from SNBT.
     *
     * @param snbt The NBT string.
     * @return The TestableItem.
     */
    fun testableItemFromSNBT(snbt: String): TestableItem

    /**
     * Apply data components to an item.
     *
     * Components use the same format as item components in commands, keyed by
     * component id (for example `minecraft:attribute_modifiers`) and
     * valued with plain objects: maps, lists, strings, numbers, and booleans.
     *
     * Setting `minecraft:attribute_modifiers` merges with the base
     * item's own modifiers rather than replacing them outright: a configured
     * modifier replaces the default for the same attribute and slot, and any
     * default it says nothing about is kept. Every other component replaces the
     * item's value for that component.
     *
     * @param item       The item.
     * @param components The components to apply.
     * @return The result, holding the new item and any components that failed.
     */
    fun withComponents(item: ItemStack, components: Map<String, Any>): ItemComponentResult

    /**
     * Get the data components on an item.
     *
     * @param item The item.
     * @return The components, keyed by component id.
     */
    fun getComponents(item: ItemStack): Map<String, Any?>

    /**
     * Get a data component on an item.
     *
     * @param item The item.
     * @param key  The component id, for example `minecraft:food`.
     * @return The component value, or null if the item does not have it.
     */
    fun getComponent(item: ItemStack, key: String): Any?

    /**
     * Remove data components from an item.
     *
     * Removing a component the item does not have does nothing, and unknown
     * component ids are skipped.
     *
     * @param item The item.
     * @param keys The component ids to remove.
     * @return A copy of the item without those components.
     */
    fun removeComponents(item: ItemStack, keys: Collection<String>): ItemStack

    /**
     * Get the texture of a skull.
     *
     * @param meta The skull meta.
     * @return The texture, or null if not found.
     */
    fun getSkullTexture(meta: SkullMeta): String?

    /**
     * Set the texture of a skull.
     *
     * @param meta   The skull meta.
     * @param base64 The texture.
     */
    fun setSkullTexture(meta: SkullMeta, base64: String)
}
