package wiki.ecohub.modules.effectssystem.internal.mutator.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the item to the item held in a given slot.
 *
 * Registered as the `item_to_slot` mutator. Reads `slot` and `entity`.
 */
object MutatorItemToSlot : Mutator<NoCompileData>("item_to_slot") {
    override val description = "Sets the item to the item held in a given slot."

    override val categories = setOf("inventory", "player", "victim")

    override val additionalInfo = listOf("No-ops if the slot is invalid or if the entity has no item in that slot.")

    override val arguments = arguments {
        require(
            name = "slot",
            message = "You must specify the slot to take the item from!",
            description = "The slot to take the item from, e.g. mainhand, offhand, helmet, or an inventory slot number.",
            type = ArgType.STRING,
            example = "helmet"
        )
        optional(
            "entity",
            description = "The entity to read the slot from.",
            type = ArgType.STRING,
            default = "player",
            choices = listOf("player", "victim"),
            example = "player"
        )
    }

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.ITEM
        TriggerParameter.VICTIM becomes TriggerParameter.ITEM
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val entity = if (config.has("entity") && config.getString("entity").equals("victim", true)) {
            data.victim
        } else {
            data.player
        } ?: return data

        val slot = SlotTypes[config.getString("slot").lowercase()] ?: return data

        return data.copy(
            item = slot.getItems(entity).firstOrNull() ?: return data
        )
    }
}
