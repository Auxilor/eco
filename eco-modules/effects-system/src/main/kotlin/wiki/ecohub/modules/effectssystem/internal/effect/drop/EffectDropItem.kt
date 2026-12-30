package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Drops an item at the trigger location.
 *
 * Reads `item` and `add_to_drops`.
 */
object EffectDropItem : Effect<ItemStack>("drop_item") {
    override val description = "Drops an item at the trigger location."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to drop!",
            description = "The item to drop. Accepts eco item lookup strings.",
            type = ArgType.ITEM
        )
        optional(
            "add_to_drops",
            description = "If true and the trigger has a drop event, adds the item to that event's drop list instead of spawning it directly.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    /**
     * Implementation notes:
     * - `if (config.getBool("add_to_drops"))`: When add_to_drops is set and the trigger supplies a drop event, add the
     *   item into the event's drop list so it goes through the same pipeline as
     *   natural drops (multiply_drops, telekinesis). A clone is added because
     *   modifiers like multiply_drops mutate the stack in place, and compileData
     *   is shared across every invocation of this effect.
     */
    override fun onTrigger(config: Config, data: TriggerData, compileData: ItemStack): Boolean {
        val location = data.location ?: return false

        if (config.getBool("add_to_drops")) {
            val dropEvent = data.event as? EditableDropEvent
            if (dropEvent != null) {
                dropEvent.drops.add(compileData.clone())
                return true
            }
        }

        val player = data.player

        if (player == null) {
            location.world?.dropItem(location, compileData)
        } else {
            DropQueue(player)
                .setLocation(location)
                .addItem(compileData)
                .push()
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): ItemStack = Items.lookup(config.getString("item")).getItem()
}
