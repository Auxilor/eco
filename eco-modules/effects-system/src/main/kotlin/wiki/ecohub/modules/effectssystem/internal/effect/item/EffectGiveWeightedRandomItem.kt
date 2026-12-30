package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.stdlib.toWeightedList
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.Items
import wiki.ecohub.math.weight.WeightedItems
import wiki.ecohub.math.weight.WeightedList
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Gives the player one item chosen from a weighted list, optionally placing it into a specific
 * inventory slot.
 *
 * Reads `items` and `slot`.
 */
object EffectGiveWeightedRandomItem : Effect<WeightedList<WeightedItems<ItemStack>>>("give_weighted_random_item") {
    override val description = "Gives the player one item chosen from a weighted list, optionally placing it into a specific inventory slot."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "items",
            message = "You must specify the list of items to choose from!",
            description = "A list of weighted item groups. Each entry has a weight and an items list.",
            type = ArgType.DYNAMIC,
            schema = WeightedItemSpec::class
        )
        optional(
            "slot",
            description = "The inventory slot type to place the item into. If omitted the item is dropped into the player's inventory via telekinesis.",
            type = ArgType.STRING,
            example = "mainhand"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: WeightedList<WeightedItems<ItemStack>>): Boolean {
        val player = data.player ?: return false
        val item = compileData.randomOrNull()?.run { items.randomOrNull() } ?: return false

        SlotTypes[config.getFormattedString("slot", data)]?.addToSlot(player, item) ?: run {
            DropQueue(player)
                .addItem(item)
                .forceTelekinesis()
                .push()
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): WeightedList<WeightedItems<ItemStack>> {
        return config.getSubsections("items").map { section ->
            WeightedItems(
                Items.lookupAll(section.getStrings(pluralPath = "items", singularPath = "item")),
                section.getDouble("weight")
            )
        }.toWeightedList()
    }
}
