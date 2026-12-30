package wiki.ecohub.modules.effectssystem.internal.filter.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.block.container
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.countMatching
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookupAmount
import wiki.ecohub.game.item.withoutAmount
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the block is a container holding any of the given items.
 *
 * Registered as the `container_contains` filter; its value is read from the `container_contains` key.
 */
object FilterContainerContains : Filter<Collection<TestableItem>, Collection<String>>("container_contains") {
    override val description = "Matches when the block is a container holding any of the given items."
    override val categories = setOf("world", "inventory")
    override val valueType = ArgType.ITEM_LIST
    override val additionalInfo = listOf(
        "Works with chests, barrels, shulker boxes, hoppers and other containers.",
        "Add an amount to need at least that many in total, e.g. diamond 16.",
        "Does not match when the block is not a container.",
        "Passes automatically when no block is present in the trigger data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> =
        config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: Collection<TestableItem>): Boolean {
        val block = data.block ?: return true

        return block.container?.run {
            compileData.any { inventory.countMatching(it.withoutAmount) >= it.lookupAmount }
        } == true
    }

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: Collection<String>
    ): Collection<TestableItem> =
        values.map { Items.lookup(it) }.filterNot { it is EmptyTestableItem }
}
