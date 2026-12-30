package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.stdlib.toWeightedList
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.Items
import wiki.ecohub.math.weight.WeightedItems
import wiki.ecohub.math.weight.WeightedList
import wiki.ecohub.modules.effectssystem.internal.effect.item.WeightedItemSpec
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Drops one item chosen from a weighted list at the trigger location.
 *
 * Reads `items`.
 */
object EffectDropWeightedRandomItem : Effect<WeightedList<WeightedItems<ItemStack>>>("drop_weighted_random_item") {
    override val description = "Drops one item chosen from a weighted list at the trigger location."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "items",
            message = "You must specify the list of items to choose from!",
            description = "A list of weighted item groups. Each entry has a weight and an items list.",
            type = ArgType.DYNAMIC,
            schema = WeightedItemSpec::class
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: WeightedList<WeightedItems<ItemStack>>): Boolean {
        val location = data.location ?: return false
        val player = data.player
        val items = compileData.randomOrNull() ?: return false
        val item = items.items.randomOrNull() ?: return false

        if (player != null) {
            DropQueue(player)
                .addItem(item)
                .setLocation(location)
                .push()
        } else {
            location.world?.dropItem(location, item)
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): WeightedList<WeightedItems<ItemStack>> {
        val items = mutableListOf<WeightedItems<ItemStack>>()

        for (section in config.getSubsections("items")) {
            items += WeightedItems(
                Items.lookupAll(section.getStrings(pluralPath = "items", singularPath = "item")),
                section.getDouble("weight")
            )
        }

        return items.toWeightedList()
    }
}
