package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Gives the player one or more items, optionally placing them into a specific inventory slot.
 *
 * Reads `slot`.
 */
object EffectGiveItem : Effect<List<ItemStack>>("give_item") {
    override val description = "Gives the player one or more items, optionally placing them into a specific inventory slot."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            listOf("item", "items"),
            "You must specify the item to give!",
            description = "The item or list of items to give to the player.",
            type = ArgType.ITEM_LIST
        )
        optional(
            "slot",
            description = "The inventory slot type to place the item into. If omitted the item is dropped into the player's inventory via telekinesis.",
            type = ArgType.STRING,
            example = "mainhand"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: List<ItemStack>): Boolean {
        val player = data.player ?: return false

        val slotType = SlotTypes[config.getFormattedString("slot", data)]

        if (compileData.isEmpty()) return false

        slotType?.addToSlot(player, compileData.first()) ?: run {
            DropQueue(player)
                .addItems(compileData)
                .forceTelekinesis()
                .push()
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<ItemStack> =
        Items.lookupAll(config.getStrings(pluralPath = "items", singularPath = "item"))
}
