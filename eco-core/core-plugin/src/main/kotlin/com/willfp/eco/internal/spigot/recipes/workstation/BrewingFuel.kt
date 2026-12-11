package com.willfp.eco.internal.spigot.recipes.workstation

import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.recipe.workstation.BrewingRecipe
import org.bukkit.Material
import org.bukkit.block.BrewingStand
import org.bukkit.inventory.ItemStack
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val BLAZE_POWDER_USES = 20

private const val BREWING_FUEL = "minecraft:brewing_fuel"

/**
 * Fuel for custom brewing recipes, which vanilla does not charge for.
 */
class BrewingFuel(private val plugin: EcoPlugin) {
    /**
     * The fuel [recipe] uses per brew, or 0 if it needs none.
     */
    fun costOf(recipe: BrewingRecipe): Int = when {
        recipe.fuelCost != BrewingRecipe.DEFAULT_FUEL_COST -> recipe.fuelCost.coerceAtLeast(0)
        recipe.requiredFuel != null || plugin.configYml.getBool("custom-brewing-uses-fuel") -> 1
        else -> 0
    }

    /**
     * If [stand] has enough fuel to brew [recipe] once.
     */
    fun canBrew(stand: BrewingStand, recipe: BrewingRecipe): Boolean {
        val cost = costOf(recipe)
        val fuel = stand.inventory.fuel
        val requiredFuel = recipe.requiredFuel

        return when {
            cost == 0 -> true
            requiredFuel != null -> fuel != null && requiredFuel.matches(fuel) && fuel.amount >= cost
            else -> stand.fuelLevel + (fuel?.let { usesOf(it) } ?: 0) >= cost
        }
    }

    /**
     * The brew time for [recipe], sped up by the brewing fuel in [stand].
     */
    fun brewTime(stand: BrewingStand, recipe: BrewingRecipe): Int {
        val speed = stand.inventory.fuel?.let { brewingFuelNumber(it, "speed_multiplier") }
            ?.takeIf { it > 0 && costOf(recipe) > 0 }
            ?: 1.0

        return ceil(recipe.brewTime / speed).toInt()
    }

    /**
     * Takes the fuel for one brew of [recipe] from [stand], a state taken this tick. Call
     * [canBrew] first, and change the stand's items only after this, as it updates the state.
     */
    fun consume(stand: BrewingStand, recipe: BrewingRecipe) {
        val cost = costOf(recipe)
        val fuel = stand.inventory.fuel

        if (recipe.requiredFuel != null) {
            stand.inventory.fuel = fuel?.decreased(cost)
        } else if (cost > 0) {
            val refill = stand.fuelLevel < cost && fuel != null

            stand.fuelLevel = (stand.fuelLevel + (fuel?.takeIf { refill }?.let { usesOf(it) } ?: 0) - cost)
                .coerceAtLeast(0)
            stand.update()

            if (refill) {
                stand.inventory.fuel = fuel.decreased(1)
            }
        }
    }

    private fun usesOf(item: ItemStack): Int? {
        val component = Items.getComponent(item, BREWING_FUEL) as? Map<*, *>

        return when {
            component != null -> brewingFuelNumber(item, "uses")?.roundToInt() ?: BLAZE_POWDER_USES
            item.type == Material.BLAZE_POWDER -> BLAZE_POWDER_USES
            else -> null
        }
    }

    private fun brewingFuelNumber(item: ItemStack, key: String): Double? =
        ((Items.getComponent(item, BREWING_FUEL) as? Map<*, *>)?.get(key) as? Number)?.toDouble()

    private fun ItemStack.decreased(amount: Int): ItemStack? =
        if (this.amount <= amount) null else this.clone().apply { this.amount -= amount }
}
