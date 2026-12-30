package wiki.ecohub.modules.effectssystem.internal.mutator.item

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the item to whatever the player is holding in their offhand.
 *
 * Registered as the `item_to_offhand` mutator.
 */
object MutatorItemToOffhand : Mutator<NoCompileData>("item_to_offhand") {
    override val description = "Sets the item to whatever the player is holding in their offhand."

    override val categories = setOf("inventory", "player")

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.ITEM
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        return data.copy(
            item = data.player?.run { inventory.itemInOffHand }
        )
    }
}
