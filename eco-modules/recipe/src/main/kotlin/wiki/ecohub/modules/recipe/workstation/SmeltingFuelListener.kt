package wiki.ecohub.modules.recipe.workstation

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Furnace
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.FurnaceBurnEvent
import org.bukkit.event.inventory.FurnaceSmeltEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.block.container
import java.util.concurrent.ConcurrentHashMap

/**
 * Stops furnaces cooking a smelting recipe unless they burn its required fuel.
 */
internal class SmeltingFuelListener : Listener {
    private val burningFuel = ConcurrentHashMap<Location, ItemStack>()

    /**
     * Refuse to light fuel that the recipe in the furnace does not accept.
     *
     * @param event The burn event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBurn(event: FurnaceBurnEvent) {
        val smelting = (event.block.container as? Furnace)
            ?.takeUnless { event.fuel.type.isAir }
            ?.run { inventory.smelting }
            ?: return
        val requiredFuel = recipeFor(smelting, event.block.type)?.requiredFuel ?: return

        if (!requiredFuel.matches(event.fuel)) {
            event.isCancelled = true
        }
    }

    /**
     * Record the fuel a furnace lit.
     *
     * @param event The burn event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBurnMonitor(event: FurnaceBurnEvent) {
        if (event.fuel.type.isAir) {
            return
        }

        burningFuel[event.block.location] = event.fuel.clone().apply { amount = 1 }
    }

    /**
     * Refuse to cook a recipe while the furnace burns fuel it does not accept.
     *
     * @param event The smelt event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onSmelt(event: FurnaceSmeltEvent) {
        val requiredFuel = recipeFor(event.source, event.block.type)?.requiredFuel ?: return

        if (!requiredFuel.matches(burningFuel[event.block.location])) {
            event.isCancelled = true
        }
    }

    private fun recipeFor(input: ItemStack, furnace: Material): SmeltingRecipe? =
        WorkstationRecipes.getSmeltingRecipe(input, furnace)
}
