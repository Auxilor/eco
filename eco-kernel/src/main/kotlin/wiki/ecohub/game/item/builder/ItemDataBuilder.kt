package wiki.ecohub.game.item.builder

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemFlag
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import java.util.function.Supplier

/**
 * Sets the flags, metadata and components of an item being built.
 */
interface ItemDataBuilder {
    /**
     * Add ItemFlags.
     *
     * @param itemFlags The flags.
     * @return The builder.
     */
    fun addItemFlag(vararg itemFlags: ItemFlag): ItemBuilder

    /**
     * Add ItemFlags.
     *
     * @param itemFlags The flags.
     * @return The builder.
     */
    fun addItemFlag(itemFlags: Supplier<out Array<ItemFlag>?>): ItemBuilder

    /**
     * Write meta key.
     *
     * @param A     The type.
     * @param B     The type.
     * @param key   The key.
     * @param type  The type.
     * @param value The value.
     * @return The builder.
     */
    fun <A, B : Any> writeMetaKey(
        key: NamespacedKey,
        type: PersistentDataType<A, B>,
        value: B
    ): ItemBuilder

    /**
     * Write meta key.
     *
     * @param A     The type.
     * @param B     The type.
     * @param key   The key.
     * @param type  The type.
     * @param value The value.
     * @return The builder.
     */
    fun <A, B : Any> writeMetaKey(
        key: Supplier<NamespacedKey>,
        type: Supplier<PersistentDataType<A, B>>,
        value: Supplier<B>
    ): ItemBuilder

    /**
     * Set unbreakable.
     *
     * @param unbreakable If the item should be unbreakable.
     * @return The builder.
     */
    fun setUnbreakable(unbreakable: Boolean): ItemBuilder

    /**
     * Set unbreakable.
     *
     * @param unbreakable If the item should be unbreakable.
     * @return The builder.
     */
    fun setUnbreakable(unbreakable: Supplier<out Boolean?>): ItemBuilder

    /**
     * Set custom model data.
     *
     * @param data The data.
     * @return The builder.
     */
    fun setCustomModelData(data: Int?): ItemBuilder

    /**
     * Set custom model data.
     *
     * @param data The data.
     * @return The builder.
     */
    fun setCustomModelData(data: Supplier<out Int?>): ItemBuilder

    /**
     * Set data components on the item.
     *
     * Components use the same format as item components in commands, keyed by
     * component id (for example `minecraft:attribute_modifiers`) and
     * valued with plain objects: maps, lists, strings, numbers, and booleans.
     * They are applied when the item is built.
     *
     * Invalid components are skipped silently; use
     * [Items.withComponents] to be told which
     * components failed.
     *
     * @param components The components.
     * @return The builder.
     */
    fun setComponents(components: Map<String, Any?>): ItemBuilder

    /**
     * Set data components on the item.
     *
     * @param components The components, as a config section keyed by component id.
     * @return The builder.
     */
    fun setComponents(components: Config): ItemBuilder
}
