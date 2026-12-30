package wiki.ecohub.modules.effectssystem.internal.effect.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.block.container
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookupAmount
import wiki.ecohub.game.item.removeMatching
import wiki.ecohub.game.item.withoutAmount
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `container_remove_item`.
 *
 * Takes an item out of the container at the trigger block. Reads `item` and `give_to_player`.
 */
object EffectContainerRemoveItem : Effect<TestableItem>("container_remove_item") {
    override val description = "Takes an item out of the container at the trigger block."
    override val categories = setOf("world", "inventory")
    override val additionalInfo = listOf(
        "Takes up to the amount given; fewer if the container has fewer."
    )

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to remove!",
            description = "The item to remove, with an optional amount.",
            type = ArgType.ITEM,
            example = "diamond 16"
        )
        optional(
            name = "give_to_player",
            description = "Whether to give the removed items to the player. Items that do not fit are dropped at the player.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableItem): Boolean {
        val removed = data.block?.container?.run {
            inventory.removeMatching(compileData.withoutAmount, compileData.lookupAmount)
        }.orEmpty()

        val player = data.player

        if (player != null && removed.isNotEmpty() && config.getBoolOrNull("give_to_player") != false) {
            DropQueue(player)
                .addItems(removed)
                .forceTelekinesis()
                .push()
        }

        return removed.isNotEmpty()
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableItem =
        Items.lookup(config.getString("item"))
}
