package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fills the stack in the player's main hand up to its maximum size.
 *
 * Reads `amount`.
 */
object EffectFillHeldStack : Effect<NoCompileData>("fill_held_stack") {
    override val description = "Fills the stack in the player's main hand up to its maximum size."
    override val categories = setOf("player", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "amount",
            description = "The stack size to set. Defaults to the item's maximum stack size. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "64"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val item = player.inventory.getItem(EquipmentSlot.HAND)

        if (item.type.isAir) {
            return false
        }

        val amount = if (config.has("amount")) {
            config.getIntFromExpression("amount", data)
        } else {
            item.maxStackSize
        }

        item.amount = amount.coerceIn(minimumValue = 1, maximumValue = item.maxStackSize)
        player.inventory.setItem(EquipmentSlot.HAND, item)

        return true
    }
}
