package wiki.ecohub.game.entity.player

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.drop.DropQueue

/**
 * Give the player [items], dropping at their feet whatever does not fit in their inventory. Call
 * on the thread that owns the player.
 *
 * @param items The items.
 */
fun Player.giveOrDrop(items: Collection<ItemStack>) {
    DropQueue(this).addItems(items).giveDirectly().push()
}

/**
 * Give the player [items], dropping at their feet whatever does not fit in their inventory. Call
 * on the thread that owns the player.
 *
 * @param items The items.
 */
fun Player.giveOrDrop(vararg items: ItemStack) {
    giveOrDrop(items.asList())
}

/**
 * Give the player [amount] of [item], split into full stacks, dropping at their feet whatever does
 * not fit in their inventory. Call on the thread that owns the player.
 *
 * @param item The item; its own amount is ignored.
 * @param amount How many to give. Nothing is given when it is below 1.
 */
fun Player.giveOrDrop(item: ItemStack, amount: Int) {
    val stackSize = item.maxStackSize.coerceAtLeast(1)

    giveOrDrop(
        (amount downTo 1 step stackSize).map { remaining ->
            item.clone().apply { this.amount = minOf(a = remaining, b = stackSize) }
        }
    )
}
