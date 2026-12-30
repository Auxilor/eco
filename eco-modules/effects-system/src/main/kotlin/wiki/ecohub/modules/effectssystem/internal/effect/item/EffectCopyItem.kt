package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Copies the item from one inventory slot into another slot.
 *
 * Reads `from_slot` and `to_slot`.
 */
object EffectCopyItem : Effect<NoCompileData>("copy_item") {
    override val description = "Copies the item from one inventory slot into another slot."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "from_slot",
            message = "You must specify the source slot!",
            description = "The slot to copy the item from, e.g. mainhand or offhand.",
            type = ArgType.STRING,
            example = "mainhand"
        )
        require(
            name = "to_slot",
            message = "You must specify the destination slot!",
            description = "The slot to copy the item into.",
            type = ArgType.STRING,
            example = "offhand"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val fromSlot = SlotTypes[config.getFormattedString("from_slot", data)]?.run { getItemSlots(player).firstOrNull() } ?: return false
        val toSlot = SlotTypes[config.getFormattedString("to_slot", data)]?.run { getItemSlots(player).firstOrNull() } ?: return false
        val item = player.inventory.getItem(fromSlot)?.clone() ?: return false
        player.inventory.setItem(toSlot, item)
        return true
    }
}
