package wiki.ecohub.modules.effectssystem.internal.mutator.item

import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the item to whatever the victim is holding in their main hand.
 *
 * Registered as the `item_to_victim_hand` mutator.
 */
object MutatorItemToVictimHand : Mutator<NoCompileData>("item_to_victim_hand") {
    override val description = "Sets the item to whatever the victim is holding in their main hand."

    override val categories = setOf("inventory", "victim")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.VICTIM becomes TriggerParameter.ITEM
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            item = data.victim?.getEquippedItem(EquipmentSlot.HAND)
        )
    }
}
