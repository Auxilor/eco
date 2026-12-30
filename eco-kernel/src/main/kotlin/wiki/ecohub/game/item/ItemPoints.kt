package wiki.ecohub.game.item

import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.pdc.newPersistentDataContainer

private val itemPointsRootKey = namespacedKeyOf(namespace = "libreforge", key = "item_points")

private fun pointsPDC(item: FastItemStack): PersistentDataContainer {
    val pdc = item.persistentDataContainer
    if (!pdc.has(itemPointsRootKey, PersistentDataType.TAG_CONTAINER)) {
        pdc.set(itemPointsRootKey, PersistentDataType.TAG_CONTAINER, newPersistentDataContainer())
    }
    return checkNotNull(pdc.get(itemPointsRootKey, PersistentDataType.TAG_CONTAINER))
}

/**
 * This item's points, stored under `libreforge:item_points`.
 */
val FastItemStack.points: ItemPointsMap
    get() = ItemPointsMap(pdc = pointsPDC(this), parent = this.persistentDataContainer)

/**
 * Points stored on an item under `libreforge:item_points`.
 *
 * @property pdc The nested container.
 * @property parent The item's own container.
 */
class ItemPointsMap(
    override val pdc: PersistentDataContainer,
    override val parent: PersistentDataContainer
): GenericItemDataMap<Double>(
    PersistentDataType.DOUBLE,
    itemPointsRootKey
) {
    /**
     * Get a point value.
     *
     * @param key The key.
     * @return The value, or 0 if there is none.
     */
    override operator fun get(key: String): Double =
        super[key] ?: 0.0
}
