@file:JvmName("ItemLevelExtensions")

package wiki.ecohub.modules.progression.item

import org.bukkit.inventory.ItemStack

/**
 * The levels of this item.
 */
val ItemStack.levels: ItemLevelMap
    get() = persistentItemLevels(this)
