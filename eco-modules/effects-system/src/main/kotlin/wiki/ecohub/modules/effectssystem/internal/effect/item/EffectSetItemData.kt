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
 * Sets a custom data key on the trigger item to a given value.
 *
 * Reads `key` and `value`.
 */
object EffectSetItemData : Effect<NoCompileData>("set_item_data") {
    override val description = "Sets a custom data key on the trigger item to a given value."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the data key!",
            description = "The custom data key to set on the item.",
            type = ArgType.STRING,
            example = "custom_id"
        )
        require(
            name = "value",
            message = "You must specify the data value!",
            description = "The value to store under the given key.",
            type = ArgType.STRING,
            example = "epic_sword_tier_3"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        item.itemData[config.getFormattedString("key", data)] = config.getFormattedString("value", data)

        return true
    }
}
