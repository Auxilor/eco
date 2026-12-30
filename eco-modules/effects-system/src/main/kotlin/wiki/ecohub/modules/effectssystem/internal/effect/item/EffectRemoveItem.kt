package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.price.PriceItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a specified item (and its stack amount) from the player's inventory.
 *
 * Reads `item`.
 */
object EffectRemoveItem : Effect<TestableItem>("remove_item") {
    override val description = "Removes a specified item (and its stack amount) from the player's inventory."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to remove!",
            description = "The item to remove from the player's inventory, including its stack size.",
            type = ArgType.ITEM
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableItem): Boolean {
        val player = data.player ?: return false

        if (compileData is EmptyTestableItem) {
            return false
        }

        val amount = compileData.getItem().amount

        PriceItem(amount, compileData).pay(player)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableItem = Items.lookup(config.getString("item"))
}
