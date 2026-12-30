package wiki.ecohub.modules.effectssystem.internal.effect.item.enchant

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.addStoredEnchantment
import wiki.ecohub.game.item.canStoreEnchantments
import wiki.ecohub.game.item.removeStoredEnchantment
import wiki.ecohub.game.item.storedEnchantments
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a randomly chosen enchantment from the triggering item.
 *
 * Reads `mode`.
 */
object EffectRemoveRandomEnchant : Effect<NoCompileData>("remove_random_enchant") {
    override val description = "Removes a randomly chosen enchantment from the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        optional(
            "mode",
            description = "Set to 'level' to reduce the enchantment level by 1 instead of removing it entirely. Defaults to removing the enchantment.",
            type = ArgType.STRING,
            default = "full",
            choices = listOf("full", "level")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        val enchants = if (item.canStoreEnchantments()) {
            item.storedEnchantments
        } else {
            item.enchantments
        }

        if (enchants.isEmpty()) {
            return false
        }

        val (enchant, level) = enchants.entries.random()

        val mode = config.getStringOrNull("mode")?.lowercase() ?: "full"

        if (mode == "level" && level > 1) {
            if (item.canStoreEnchantments()) {
                item.removeStoredEnchantment(enchant)
                item.addStoredEnchantment(enchant, level - 1)
            } else {
                item.removeEnchantment(enchant)
                item.addUnsafeEnchantment(enchant, level - 1)
            }
        } else {
            if (item.canStoreEnchantments()) {
                item.removeStoredEnchantment(enchant)
            } else {
                item.removeEnchantment(enchant)
            }
        }


        return true
    }
}
