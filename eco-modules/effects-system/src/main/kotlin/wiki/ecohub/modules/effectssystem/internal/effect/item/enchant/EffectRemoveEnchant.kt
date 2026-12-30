package wiki.ecohub.modules.effectssystem.internal.effect.item.enchant

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.getEnchantment
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.canStoreEnchantments
import wiki.ecohub.game.item.removeStoredEnchantment
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a specific enchantment from the triggering item.
 *
 * Reads `enchant`.
 */
object EffectRemoveEnchant : Effect<NoCompileData>("remove_enchant") {
    override val description = "Removes a specific enchantment from the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "enchant",
            message = "You must specify the enchantment to remove!",
            description = "The enchantment to remove from the item.",
            type = ArgType.ENCHANTMENT
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val enchant = getEnchantment(config.getFormattedString("enchant", data)) ?: return false

        if (item.canStoreEnchantments()) {
            item.removeStoredEnchantment(enchant)
        } else {
            item.removeEnchantment(enchant)
        }


        return true
    }
}
