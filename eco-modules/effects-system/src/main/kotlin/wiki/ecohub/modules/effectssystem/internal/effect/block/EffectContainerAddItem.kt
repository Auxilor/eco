package wiki.ecohub.modules.effectssystem.internal.effect.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.block.container
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.countMatching
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookupAmount
import wiki.ecohub.game.item.removeMatching
import wiki.ecohub.game.item.withoutAmount
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `container_add_item`.
 *
 * Puts an item into the container at the trigger block. Reads `item` and `from_player`.
 */
object EffectContainerAddItem : Effect<TestableItem>("container_add_item") {
    override val description = "Puts an item into the container at the trigger block."
    override val categories = setOf("world", "inventory")
    override val additionalInfo = listOf(
        "Only what fits is added.",
        "With from_player, nothing happens unless the player has the full amount."
    )

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to add!",
            description = "The item to add, with an optional amount.",
            type = ArgType.ITEM,
            example = "diamond 16"
        )
        optional(
            name = "from_player",
            description = "Whether to move the items from the player's inventory instead of creating them.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableItem): Boolean {
        val container = data.block?.container?.inventory
        val fromPlayer = config.getBool("from_player")
        val player = data.player
        val amount = compileData.lookupAmount

        val canAdd = container != null && (!fromPlayer ||
            player != null && player.inventory.countMatching(compileData.withoutAmount) >= amount)

        if (canAdd) {
            val leftover = container.addItem(compileData.getItem().clone().apply { this.amount = amount })
                .values
                .sumOf { it.amount }

            if (fromPlayer) {
                player?.run { inventory.removeMatching(compileData.withoutAmount, amount - leftover) }
            }
        }

        return canAdd
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableItem =
        Items.lookup(config.getString("item"))
}
