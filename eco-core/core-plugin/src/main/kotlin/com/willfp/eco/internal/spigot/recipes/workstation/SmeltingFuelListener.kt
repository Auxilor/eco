package com.willfp.eco.internal.spigot.recipes.workstation

import com.willfp.eco.core.recipe.workstation.SmeltingRecipe
import com.willfp.eco.core.recipe.workstation.SmeltingType
import com.willfp.eco.core.recipe.workstation.WorkstationRecipes
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Furnace
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.FurnaceBurnEvent
import org.bukkit.event.inventory.FurnaceSmeltEvent
import org.bukkit.inventory.ItemStack
import java.util.concurrent.ConcurrentHashMap

internal val smeltingTypes = mapOf(
    Material.FURNACE to SmeltingType.FURNACE,
    Material.BLAST_FURNACE to SmeltingType.BLAST_FURNACE,
    Material.SMOKER to SmeltingType.SMOKER
)

/**
 * Enforces the required fuel of smelting recipes.
 *
 * A furnace that started burning before a required fuel recipe went in, or before a restart,
 * finishes that fuel without smelting the recipe. Burn events without a fuel item, which the
 * server fires while a furnace stays lit, are ignored.
 */
class SmeltingFuelListener : Listener {
    private val burningFuel = ConcurrentHashMap<Location, ItemStack>()

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBurn(event: FurnaceBurnEvent) {
        val smelting = (event.block.state as? Furnace)
            ?.takeUnless { event.fuel.type.isAir }
            ?.run { inventory.smelting }
            ?: return
        val requiredFuel = recipeFor(smelting, event.block.type)?.requiredFuel ?: return

        if (!requiredFuel.matches(event.fuel)) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBurnMonitor(event: FurnaceBurnEvent) {
        if (event.fuel.type.isAir) {
            return
        }

        burningFuel[event.block.location] = event.fuel.clone().apply { amount = 1 }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onSmelt(event: FurnaceSmeltEvent) {
        val requiredFuel = recipeFor(event.source, event.block.type)?.requiredFuel ?: return

        if (!requiredFuel.matches(burningFuel[event.block.location])) {
            event.isCancelled = true
        }
    }

    private fun recipeFor(input: ItemStack, furnace: Material): SmeltingRecipe? =
        WorkstationRecipes.getAll(SmeltingRecipe::class.java)
            .firstOrNull { it.smeltingType == smeltingTypes[furnace] && it.input.matches(input) }
}
