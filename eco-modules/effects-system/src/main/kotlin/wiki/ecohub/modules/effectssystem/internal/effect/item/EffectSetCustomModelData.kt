package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.modelData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the custom model data value on the triggering item.
 *
 * Reads `model`.
 */
object EffectSetCustomModelData : Effect<NoCompileData>("set_custom_model_data") {
    override val description = "Sets the custom model data value on the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "model",
            message = "You must specify the custom model data ID!",
            description = "The custom model data integer to apply to the item. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val meta = item

        meta.modelData = config.getIntFromExpression("model", data)

        return true
    }
}
