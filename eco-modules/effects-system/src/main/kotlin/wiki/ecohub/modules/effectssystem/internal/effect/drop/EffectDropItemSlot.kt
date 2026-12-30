package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val DROP_SPEED = 0.3

/**
 * Drops items from a specific inventory slot.
 *
 * Reads `slot` and `amount`.
 */
object EffectDropItemSlot : Effect<NoCompileData>("drop_item_slot") {
    override val description = "Drops items from a specific inventory slot."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "slot",
            message = "You must specify the slot to drop the item from!",
            description = "The inventory slot to drop items from, e.g. mainhand or slot_0.",
            type = ArgType.STRING,
            example = "mainhand"
        )
        optional(
            "amount",
            description = "How many items to drop. If omitted, drops the entire stack.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val slotType = SlotTypes[config.getFormattedString("slot", data)] ?: return false
        val amount = config.getIntFromExpression("amount", player).takeIf { it > 0 }

        for (slot in slotType.getItemSlots(player)) {
            val item = player.inventory.getItem(slot) ?: return false

            if (!item.isEcoEmpty && (amount == null || item.amount >= amount)) {
                dropFromSlot(player, slot, item, amount ?: item.amount)
            }
        }

        return true
    }

    private fun dropFromSlot(player: Player, slot: Int, item: ItemStack, amount: Int) {
        val toLeave = item.amount - amount
        val itemToSet = if (toLeave <= 0) null else item.clone().apply { this.amount = toLeave }
        val itemToDrop = item.clone().apply { this.amount = amount }

        val drop = player.location.world.dropItem(player.eyeLocation, itemToDrop)
        drop.velocity = player.eyeLocation.direction.clone().multiply(DROP_SPEED)

        player.inventory.setItem(slot, itemToSet)
    }
}
