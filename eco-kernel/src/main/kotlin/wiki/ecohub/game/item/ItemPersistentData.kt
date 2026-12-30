package wiki.ecohub.game.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.platform.Platform

/**
 * Reads the persistent data of an item the way the server platform allows.
 */
internal interface ItemPersistentData {
    /**
     * Read a value from the persistent data of an item.
     *
     * @param P The type stored.
     * @param C The type read.
     * @param item The item.
     * @param key  The key.
     * @param type The data type.
     * @return The value, or null if there is none.
     */
    fun <P : Any, C : Any> get(item: ItemStack, key: NamespacedKey, type: PersistentDataType<P, C>): C?

    /**
     * Holds the implementation for the running platform.
     */
    companion object {
        /** Only the chosen implementation loads, so Spigot never resolves a Paper type. */
        val current: ItemPersistentData =
            if (Platform.current.isPaper) PaperItemPersistentData else SpigotItemPersistentData
    }
}

/**
 * Spigot only has persistent data on the item meta, so it is read through a copy of the meta.
 */
internal object SpigotItemPersistentData : ItemPersistentData {
    override fun <P : Any, C : Any> get(item: ItemStack, key: NamespacedKey, type: PersistentDataType<P, C>): C? =
        item.itemMeta?.run { persistentDataContainer.get(key, type) }
}
