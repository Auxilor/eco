package wiki.ecohub.modules.progression.item

import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.modules.progression.level.LevelData
import wiki.ecohub.modules.progression.level.LevelType
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.pdc.get
import wiki.ecohub.data.pdc.newPersistentDataContainer
import wiki.ecohub.data.pdc.set
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.fast

private val key = namespacedKeyOf(namespace = "libreforge", key = "item_levels")
private const val LEVEL_KEY = "level"
private const val XP_KEY = "xp"

/**
 * An [ItemLevelMap] stored in the item's persistent data, under `libreforge:item_levels`.
 *
 * @param pdc The item levels container, or null if the item has none yet.
 * @param parent The item's own persistent data container, written back to on every change.
 * @param itemStack The item.
 */
class PersistentItemLevelMap(
    private var pdc: PersistentDataContainer?,
    private val parent: PersistentDataContainer,
    itemStack: ItemStack
) : ItemLevelMap(itemStack) {
    override operator fun get(level: LevelType?): LevelData {
        val levelContainer = level?.let { pdc?.get(it.id, PersistentDataType.TAG_CONTAINER) } ?: return LevelData.BASE

        return LevelData(
            checkNotNull(levelContainer.get(LEVEL_KEY, PersistentDataType.INTEGER)),
            checkNotNull(levelContainer.get(XP_KEY, PersistentDataType.DOUBLE))
        )
    }

    override operator fun set(level: LevelType, value: LevelData) {
        require(value.level >= 0) { "Level must be positive" }
        require(value.xp >= 0) { "XP must be positive" }

        val container = pdc ?: newPersistentDataContainer().also { pdc = it }
        val levelContainer = container.get(level.id, PersistentDataType.TAG_CONTAINER) ?: newPersistentDataContainer()

        levelContainer.set(LEVEL_KEY, PersistentDataType.INTEGER, value.level)
        levelContainer.set(XP_KEY, PersistentDataType.DOUBLE, value.xp)

        container.set(level.id, PersistentDataType.TAG_CONTAINER, levelContainer)
        parent.set(key, PersistentDataType.TAG_CONTAINER, container)
    }

    override fun refresh() {
        pdc = levelsPDC(itemStack.fast())
    }
}

/**
 * Get the persistent item levels of an item.
 *
 * @param itemStack The item.
 * @return The item levels.
 */
fun persistentItemLevels(itemStack: ItemStack): ItemLevelMap {
    val fast = itemStack.fast()
    return PersistentItemLevelMap(
        pdc = levelsPDC(fast),
        parent = fast.persistentDataContainer,
        itemStack
    )
}

private fun levelsPDC(item: FastItemStack): PersistentDataContainer? {
    val pdc = item.persistentDataContainer

    return pdc.get(key, PersistentDataType.TAG_CONTAINER)
}
