package wiki.ecohub.modules.recipe.workstation

import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.BrewerInventory
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

/**
 * Check if a slot has no item in it.
 *
 * @param slot The slot.
 * @return If the slot is empty.
 */
internal fun Inventory.isSlotEmpty(slot: Int): Boolean {
    val current = getItem(slot)

    return current == null || current.type.isAir
}

/**
 * Get if the player clicks a slot of the opened [type] of workstation with an item on the cursor.
 *
 * @param type The type of the workstation inventory.
 * @return If the item may be placed in the slot.
 */
internal fun InventoryClickEvent.isPlacing(type: InventoryType): Boolean {
    val isWorkstationSlot = inventory.type == type && rawSlot in 0 until inventory.size
    return isWorkstationSlot && !cursor.type.isAir && (isLeftClick || isRightClick)
}

/**
 * Put one item from the player's cursor into a slot.
 *
 * @param cursor The item on the cursor.
 * @param inventory The inventory.
 * @param slot The slot.
 */
internal fun Player.placeOneFromCursor(cursor: ItemStack, inventory: Inventory, slot: Int) {
    placeFromCursor(cursor, inventory, slot, amount = 1)
}

/**
 * Put items from the player's cursor into a slot that is empty or holds the same item, up to a full stack.
 *
 * @param cursor The items on the cursor.
 * @param inventory The inventory.
 * @param slot The slot.
 * @param amount The most items to put in.
 */
internal fun Player.placeFromCursor(cursor: ItemStack, inventory: Inventory, slot: Int, amount: Int) {
    val present = inventory.getItem(slot)?.takeUnless { it.type.isAir }
    val presentAmount = present?.amount ?: 0
    val placed = minOf(a = amount, b = cursor.maxStackSize - presentAmount)

    if (placed > 0 && (present == null || present.isSimilar(cursor))) {
        inventory.setItem(slot, cursor.clone().apply { this.amount = presentAmount + placed })
        setItemOnCursor(cursor.clone().apply { this.amount -= placed }.takeIf { it.amount > 0 })
        updateInventory()
    }
}

/**
 * Take one item from the ingredient slot.
 *
 * @param ingredient The item in the ingredient slot.
 */
internal fun BrewerInventory.useOneIngredient(ingredient: ItemStack) {
    this.ingredient = if (ingredient.amount <= 1) null else ingredient.clone().apply { amount-- }
}
