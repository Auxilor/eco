package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.HolderStates
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a number of items from the player's main hand.
 *
 * Reads `amount`.
 */
object EffectConsumeHeldItem : Effect<NoCompileData>("consume_held_item") {
    override val description = "Removes a number of items from the player's main hand."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of items to consume!",
            description = "The number of items to remove from the main hand. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val amount = config.getIntFromExpression("amount", data)

        val item = player.inventory.getItem(EquipmentSlot.HAND)

        val newAmount = item.amount - amount
        if (newAmount <= 0) {
            item.amount = 0
        } else {
            item.amount = newAmount
        }

        player.inventory.setItem(EquipmentSlot.HAND, item)

        HolderStates.markAllProviders(player.toDispatcher())

        return true
    }
}
