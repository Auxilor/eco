package wiki.ecohub.modules.recipe.workstation

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.BrewingStand
import org.bukkit.event.inventory.BrewingStandFuelEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.getComponent
import wiki.ecohub.game.item.lookup.TestableItem
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val BLAZE_POWDER_USES = 20

private const val BREWING_FUEL = "minecraft:brewing_fuel"

/**
 * Fuel for custom brewing recipes, which vanilla does not charge for.
 *
 * @constructor Create the fuel tracker.
 * @param plugin The plugin, whose config holds `custom-brewing-uses-fuel`.
 */
internal class BrewingFuel(private val plugin: EcoPlugin) {
    private class Refill(val item: ItemStack, val uses: Int)

    private val refills = ConcurrentHashMap<Location, Refill>()

    /**
     * Get the fuel a recipe uses per brew.
     *
     * @param recipe The recipe.
     * @return The fuel used, or 0 if it needs none.
     */
    fun costOf(recipe: BrewingRecipe): Int = when {
        recipe.fuelCost != BrewingRecipe.DEFAULT_FUEL_COST -> recipe.fuelCost.coerceAtLeast(0)
        recipe.requiredFuel != null || plugin.configYml.getBool("custom-brewing-uses-fuel") -> 1
        else -> 0
    }

    /**
     * Get if a brewing stand has enough fuel to brew a recipe once.
     *
     * @param stand The brewing stand.
     * @param recipe The recipe.
     * @return If it can brew.
     */
    fun canBrew(stand: BrewingStand, recipe: BrewingRecipe): Boolean {
        val cost = costOf(recipe)
        val requiredFuel = recipe.requiredFuel

        return when {
            cost == 0 -> true
            requiredFuel != null -> requiredFuelCount(stand, requiredFuel) >= cost
            else -> itemsNeeded(stand.fuelLevel, cost, stand.inventory.fuel) != null
        }
    }

    /**
     * Record a refill the stand took from its fuel slot by itself, so a required fuel it took
     * can still pay for a custom brew.
     *
     * @param event The fuel event.
     */
    fun recordRefill(event: BrewingStandFuelEvent) {
        if (event.isConsuming) {
            refills[event.block.location] = Refill(event.fuel.clone().apply { amount = 1 }, event.fuelPower)
        }
    }

    /**
     * Get the brew time of a recipe, sped up by the brewing fuel that pays for it: a recorded
     * refill of its required fuel, or else the fuel in the stand.
     *
     * @param stand The brewing stand.
     * @param recipe The recipe.
     * @return The brew time in ticks.
     */
    fun brewTime(stand: BrewingStand, recipe: BrewingRecipe): Int {
        val refill = refills[stand.location]
            ?.takeIf { recipe.requiredFuel?.let { requiredFuel -> hasRefilled(stand, requiredFuel) } == true }
        val speed = (refill?.item ?: stand.inventory.fuel)?.let { brewingFuelNumber(it, "speed_multiplier") }
            ?.takeIf { it > 0 && costOf(recipe) > 0 }
            ?: 1.0

        return ceil(recipe.brewTime / speed).toInt()
    }

    /**
     * Take the fuel for one brew of a recipe from a brewing stand state taken this tick. Call
     * [canBrew] first, and change the stand's items only after this, as it updates the state.
     *
     * @param stand The brewing stand.
     * @param recipe The recipe.
     */
    fun consume(stand: BrewingStand, recipe: BrewingRecipe) {
        val cost = costOf(recipe)
        val fuel = stand.inventory.fuel
        val requiredFuel = recipe.requiredFuel

        if (requiredFuel != null) {
            val fromRefill = if (hasRefilled(stand, requiredFuel) && cost > 0) 1 else 0

            if (fromRefill > 0) {
                refills.remove(stand.location)
                stand.fuelLevel = 0
                stand.update()
            }

            stand.inventory.fuel = fuel?.decreased(cost - fromRefill)
        } else if (cost > 0) {
            refills.remove(stand.location)
            val items = itemsNeeded(stand.fuelLevel, cost, fuel) ?: 0

            stand.fuelLevel = (stand.fuelLevel + items * (fuel?.let { usesOf(it) } ?: 0) - cost).coerceAtLeast(0)
            stand.update()

            if (items > 0) {
                stand.inventory.fuel = fuel?.decreased(items)
            }
        }
    }

    private fun requiredFuelCount(stand: BrewingStand, requiredFuel: TestableItem): Int =
        (stand.inventory.fuel?.takeIf { requiredFuel.matches(it) }?.amount ?: 0) +
            if (hasRefilled(stand, requiredFuel)) 1 else 0

    private fun hasRefilled(stand: BrewingStand, requiredFuel: TestableItem): Boolean =
        refills[stand.location]?.let { stand.fuelLevel == it.uses && requiredFuel.matches(it.item) } == true

    private fun itemsNeeded(fuelLevel: Int, cost: Int, fuel: ItemStack?): Int? {
        val uses = fuel?.let { usesOf(it) }?.takeIf { it > 0 }

        return when {
            fuelLevel >= cost -> 0
            uses == null -> null
            else -> ((cost - fuelLevel + uses - 1) / uses).takeIf { it <= fuel.amount }
        }
    }

    private fun usesOf(item: ItemStack): Int? = when {
        item.getComponent(BREWING_FUEL) is Map<*, *> -> brewingFuelNumber(item, "uses")?.roundToInt() ?: BLAZE_POWDER_USES
        item.type == Material.BLAZE_POWDER -> BLAZE_POWDER_USES
        else -> null
    }

    private fun brewingFuelNumber(item: ItemStack, key: String): Double? =
        ((item.getComponent(BREWING_FUEL) as? Map<*, *>)?.get(key) as? Number)?.toDouble()

    private fun ItemStack.decreased(amount: Int): ItemStack? =
        if (this.amount <= amount) null else this.clone().apply { this.amount -= amount }
}
