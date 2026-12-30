package wiki.ecohub.modules.recipe.anvil

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.inventory.AnvilInventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.recipe.workstation.AnvilRecipe
import wiki.ecohub.modules.recipe.workstation.WorkstationRecipes

private const val RESULT_SLOT = 2

/**
 * Keeps the cost of anvil results on Spigot.
 *
 * Spigot sets the cost to 0 after [PrepareAnvilEvent] when vanilla can't combine the two items, and an
 * anvil never hands over a result that costs 0. Paper does it before the event. Only register on Spigot.
 *
 * @param plugin The plugin, used for scheduling.
 */
internal class SpigotAnvilCostListener(private val plugin: EcoPlugin) : Listener {
    /**
     * Set the cost again a tick later, for the results of eco recipes and other custom items.
     *
     * @param event The prepare event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onPrepareAnvil(event: PrepareAnvilEvent) {
        val inventory = event.inventory
        val result = event.result?.clone()
        val cost = inventory.repairCost

        if (result == null || cost <= 0 || !isFromEco(inventory, result)) {
            return
        }

        plugin.scheduler.onEntity(event.view.player).run {
            if (inventory.repairCost <= 0 && inventory.getItem(RESULT_SLOT)?.isSimilar(result) == true) {
                inventory.repairCost = cost
            }
        }
    }

    private fun isFromEco(inventory: AnvilInventory, result: ItemStack): Boolean =
        Items.isCustomItem(result) || WorkstationRecipes.getAll(AnvilRecipe::class.java).any { recipe ->
            recipe.base.matches(inventory.getItem(0)) && recipe.material?.matches(inventory.getItem(1)) != false
        }
}
