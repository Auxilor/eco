package wiki.ecohub.modules.effectssystem.internal.effect.item.enchant

import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.getEnchantment
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.addStoredEnchantment
import wiki.ecohub.game.item.canStoreEnchantments
import wiki.ecohub.game.item.removeStoredEnchantment
import wiki.ecohub.game.item.storedEnchantments
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Adds levels to an enchantment the triggering item already has, removing it at 0.
 *
 * Reads `enchant`, `levels` and `allow_unsafe`.
 */
object EffectAddEnchantLevel : Effect<NoCompileData>("add_enchant_level") {
    override val description = "Adds levels to an enchantment the triggering item already has, removing it at 0."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "enchant",
            message = "You must specify the enchantment to level!",
            description = "The enchantment to level, e.g. sharpness.",
            type = ArgType.ENCHANTMENT
        )
        require(
            name = "levels",
            message = "You must specify the levels to add!",
            description = "The levels to add. Use a negative number to remove levels. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1"
        )
        optional(
            "allow_unsafe",
            description = "If true, the enchantment can go above its max level.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val enchant = getEnchantment(config.getFormattedString("enchant", data)) ?: return false
        val current = item.levelOf(enchant)

        if (current <= 0) {
            return false
        }

        val target = (current.toLong() + config.getIntFromExpression("levels", data))
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
        val level = if (config.getBool("allow_unsafe")) {
            target
        } else {
            target.coerceAtMost(enchant.maxLevel.coerceAtLeast(current))
        }

        item.setLevel(enchant, level)

        return true
    }

    private fun ItemStack.levelOf(enchant: Enchantment): Int =
        if (canStoreEnchantments()) storedEnchantments[enchant] ?: 0 else getEnchantmentLevel(enchant)

    private fun ItemStack.setLevel(enchant: Enchantment, level: Int) {
        val stored = canStoreEnchantments()
        when {
            stored && level > 0 -> addStoredEnchantment(enchant, level)
            stored -> removeStoredEnchantment(enchant)
            level > 0 -> addUnsafeEnchantment(enchant, level)
            else -> removeEnchantment(enchant)
        }
    }
}
