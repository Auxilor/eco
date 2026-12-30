package wiki.ecohub.modules.effectssystem.internal.filter.item

import org.bukkit.block.BrewingStand
import org.bukkit.block.Furnace
import org.bukkit.event.inventory.BrewingStandFuelEvent
import org.bukkit.event.inventory.FurnaceBurnEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the fuel is one of the given items.
 *
 * Registered as the `fuel_items` filter; its value is read from the `fuel_items` key.
 */
object FilterFuelItems : Filter<Collection<TestableItem>, Collection<String>>("fuel_items") {
    override val description = "Matches when the fuel is one of the given items."
    override val categories = setOf("inventory")
    override val valueType = ArgType.ITEM_LIST
    override val additionalInfo = listOf(
        "Checks the burning fuel for consume_brewing_fuel and consume_cooking_fuel.",
        "Otherwise checks the fuel slot of the brewing stand or furnace at the trigger block.",
        "Passes automatically when there is no fuel to check."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> =
        config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: Collection<TestableItem>): Boolean {
        val fuel = when (val event = data.event) {
            is BrewingStandFuelEvent -> event.fuel
            is FurnaceBurnEvent -> event.fuel
            else -> when (val state = data.block?.state) {
                is BrewingStand -> state.inventory.fuel
                is Furnace -> state.inventory.fuel
                else -> null
            }
        }

        return fuel == null || compileData.any { it.matches(fuel) }
    }

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: Collection<String>
    ): Collection<TestableItem> =
        values.map { Items.lookup(it) }
}
