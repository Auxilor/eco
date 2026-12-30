package wiki.ecohub.modules.effectssystem.internal.effect.item.enchant

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.getEnchantment
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.addStoredEnchantment
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Adds an enchantment to the triggering item.
 *
 * Reads `enchant` and `level`.
 */
object EffectAddEnchant : Effect<NoCompileData>("add_enchant") {
    override val description = "Adds an enchantment to the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "enchant",
            message = "You must specify the enchantment to add!",
            description = "The enchantment to add, e.g. sharpness.",
            type = ArgType.ENCHANTMENT
        )
        require(
            name = "level",
            message = "You must specify the level of the enchantment to add!",
            description = "The level of the enchantment to add. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% + 1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val meta = item

        val enchant = getEnchantment(config.getFormattedString("enchant", data)) ?: return false
        val level = config.getIntFromExpression("level", data)

        if (meta.type == materialOf("minecraft:enchanted_book")) {
            meta.addStoredEnchantment(enchant, level)
        } else {
            meta.addUnsafeEnchantment(enchant, level)
        }


        return true
    }
}
