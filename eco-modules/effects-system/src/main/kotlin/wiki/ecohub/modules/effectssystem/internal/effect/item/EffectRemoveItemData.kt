package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.itemData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a custom persistent data entry from the triggering item by its key.
 *
 * Reads `key`.
 */
object EffectRemoveItemData : Effect<NoCompileData>("remove_item_data") {
    override val description = "Removes a custom persistent data entry from the triggering item by its key."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the data key!",
            description = "The key of the custom item data entry to remove.",
            type = ArgType.STRING,
            example = "custom_id"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        item.itemData.remove(config.getFormattedString("key", data))

        return true
    }
}
