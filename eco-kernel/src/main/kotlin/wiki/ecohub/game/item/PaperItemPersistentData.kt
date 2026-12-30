package wiki.ecohub.game.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

/**
 * Paper has a read-only view of the persistent data on the item itself, which reads it without
 * copying the meta.
 */
internal object PaperItemPersistentData : ItemPersistentData {
    override fun <P : Any, C : Any> get(item: ItemStack, key: NamespacedKey, type: PersistentDataType<P, C>): C? =
        item.persistentDataContainer.get(key, type)
}
