package wiki.ecohub.modules.effectssystem.internal.effect.drop

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Drops one randomly chosen item from a list at the trigger location.
 */
object EffectDropRandomItem : Effect<List<ItemStack>>("drop_random_item") {
    override val description = "Drops one randomly chosen item from a list at the trigger location."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            listOf("items", "item"),
            "You must specify the list of items to choose from!",
            description = "The pool of items to choose from. One is picked at random per trigger.",
            type = ArgType.ITEM_LIST
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: List<ItemStack>): Boolean {
        val location = data.location ?: return false
        val player = data.player
        val item = compileData.randomOrNull() ?: return false

        if (player != null) {
            DropQueue(player)
                .addItem(item)
                .setLocation(location)
                .push()
        } else {
            location.world?.dropItem(location, item)
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<ItemStack> =
        Items.lookupAll(config.getStrings(pluralPath = "items", singularPath = "item"))
}
