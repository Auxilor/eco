package wiki.ecohub.core.event.patch

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.enchantment.PrepareItemEnchantEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.AnvilInventory
import wiki.ecohub.game.item.keyString
import wiki.ecohub.game.item.lookup.ItemArgParsers
import wiki.ecohub.game.item.storedEnchantments

/**
 * The only item with stored enchantments.
 */
private const val ENCHANTED_BOOK = "minecraft:enchanted_book"

/**
 * Stops items marked as unenchantable from being enchanted in an enchanting table or anvil.
 */
object UnenchantablePatch : Listener {
    /**
     * Cancel enchanting an unenchantable item in an enchanting table.
     *
     * @param event The event.
     */
    @EventHandler
    fun onPrepareEnchant(event: PrepareItemEnchantEvent) {
        if (!ItemArgParsers.unenchantable.test(event.item)) return
        event.isCancelled = true
    }

    // PrepareAnvilEvent is unreliable when plugins like EcoEnchants recalculate the result
    // asynchronously at HIGHEST priority. Block at click time instead, where the async
    // task has already completed and the final result is known.
    /**
     * Cancel taking an anvil result that changes the enchantments of an unenchantable item.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun onAnvilClick(event: InventoryClickEvent) {
        if (event.rawSlot != 2) return
        val inventory = event.view.topInventory as? AnvilInventory ?: return

        val left = inventory.getItem(0) ?: return
        val leftMeta = left
        if (!ItemArgParsers.unenchantable.test(leftMeta)) return

        val result = inventory.getItem(2) ?: return
        val resultMeta = result

        val leftEnchants = if (leftMeta.type.keyString == ENCHANTED_BOOK) leftMeta.storedEnchantments else leftMeta.enchantments
        val resultEnchants = if (resultMeta.type.keyString == ENCHANTED_BOOK) resultMeta.storedEnchantments else resultMeta.enchantments

        if (leftEnchants != resultEnchants) {
            event.isCancelled = true
            inventory.setItem(2, null)
        }
    }
}
