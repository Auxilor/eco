package wiki.ecohub.game.item

import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.pdc.get
import wiki.ecohub.data.pdc.newPersistentDataContainer
import wiki.ecohub.data.pdc.remove
import wiki.ecohub.data.pdc.set

/**
 * A map of values stored in a container nested inside an item's persistent data.
 *
 * Every change is written back to the parent container.
 *
 * @param T The value type.
 * @param dataType The persistent data type of the values.
 * @param rootKey The key the nested container is stored under.
 */
abstract class GenericItemDataMap<T : Any>(
    private val dataType: PersistentDataType<T, T>,
    private val rootKey: NamespacedKey,
) {
    /** The nested container the values live in. */
    protected abstract val pdc: PersistentDataContainer
    /** The item's own container, which the nested container is written back to. */
    protected abstract val parent: PersistentDataContainer

    /**
     * Get a value.
     *
     * @param key The key.
     * @return The value, or null if there is none.
     */
    open operator fun get(key: String): T? = pdc.get(key, dataType)

    /**
     * Set a value.
     *
     * @param key The key.
     * @param value The value.
     */
    operator fun set(key: String, value: T) {
        pdc.set(key, dataType, value)
        parent.set(rootKey, PersistentDataType.TAG_CONTAINER, pdc)
    }

    /**
     * Remove a value.
     *
     * @param type The key.
     */
    operator fun minusAssign(type: String) {
        remove(type)
    }

    /**
     * Remove a value.
     *
     * @param key The key.
     */
    fun remove(key: String) {
        pdc.remove(key)
        parent.set(rootKey, PersistentDataType.TAG_CONTAINER, pdc)
    }
}

/**
 * String data stored on an item under `libreforge:item_data`.
 *
 * @property pdc The nested container.
 * @property parent The item's own container.
 */
class ItemDataMap(
    override val pdc: PersistentDataContainer,
    override val parent: PersistentDataContainer
) : GenericItemDataMap<String>(
    PersistentDataType.STRING,
    itemDataRootKey
)

private val itemDataRootKey = namespacedKeyOf(namespace = "libreforge", key = "item_data")

private fun itemDataPDC(item: FastItemStack): PersistentDataContainer {
    val pdc = item.persistentDataContainer
    if (!pdc.has(itemDataRootKey, PersistentDataType.TAG_CONTAINER)) {
        pdc.set(itemDataRootKey, PersistentDataType.TAG_CONTAINER, newPersistentDataContainer())
    }
    return checkNotNull(pdc.get(itemDataRootKey, PersistentDataType.TAG_CONTAINER))
}

/**
 * This item's string data, stored under `libreforge:item_data`.
 */
val FastItemStack.itemData: ItemDataMap
    get() = ItemDataMap(pdc = itemDataPDC(this), parent = this.persistentDataContainer)
