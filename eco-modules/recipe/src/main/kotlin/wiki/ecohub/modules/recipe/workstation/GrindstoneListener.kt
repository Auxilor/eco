package wiki.ecohub.modules.recipe.workstation

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Lets players place eco grindstone recipe inputs into a grindstone.
 *
 * Handles clicks on the two input slots itself, since vanilla refuses items it cannot grind, and places one item from
 * the cursor.
 *
 * @param plugin The plugin, used for scheduling.
 */
class GrindstoneListener(private val plugin: EcoPlugin) : Listener {
    /**
     * Place the item on the cursor when a player clicks an input slot that an eco recipe takes it in.
     *
     * @param event The click event.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPlace(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player
        val cursor = event.cursor
        if (player == null || !event.isPlacing(InventoryType.GRINDSTONE)) return

        val slot = event.rawSlot
        val isInput = WorkstationRecipes.getAll(GrindstoneRecipe::class.java).any { recipe ->
            when (slot) {
                0 -> recipe.item1.matches(cursor)
                1 -> recipe.item2?.matches(cursor) == true
                else -> false
            }
        }

        if (isInput) {
            val isWholeStack = event.isLeftClick
            event.isCancelled = true
            plugin.scheduler.onEntity(player).run { placeInput(player, cursor, slot, isWholeStack) }
        }
    }

    private fun placeInput(player: Player, cursor: ItemStack, slot: Int, isWholeStack: Boolean) {
        val topInventory = player.openInventory.topInventory
        val held = player.itemOnCursor

        if (topInventory.type == InventoryType.GRINDSTONE && held.isSimilar(cursor)) {
            player.placeFromCursor(held, topInventory, slot, if (isWholeStack) held.amount else 1)
        }
    }
}
