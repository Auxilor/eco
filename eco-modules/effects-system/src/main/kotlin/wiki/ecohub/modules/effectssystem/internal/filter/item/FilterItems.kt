package wiki.ecohub.modules.effectssystem.internal.filter.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.matches
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the held item matches one of the given item types.
 *
 * Registered as the `items` filter; its value is read from the `items` key.
 */
object FilterItems : Filter<Collection<TestableItem>, Collection<String>>("items") {
    override val description = "Matches when the held item matches one of the given item types."
    override val categories = setOf("inventory")
    override val valueType = ArgType.ITEM_LIST
    override val additionalInfo = listOf("Passes automatically when no items are present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: Collection<TestableItem>): Boolean {
        val itemList = listOf(data.item)

        val unfilteredItems = (data.event as? EditableDropEvent)?.run { items.map { it.item } } ?: itemList

        val items = unfilteredItems.filterNotNull()

        if (items.isEmpty()) {
            return true
        }

        return compileData.matches(items)
    }

    override fun makeCompileData(
        config: Config, context: ViolationContext, values: Collection<String>
    ): Collection<TestableItem> = values.map { Items.lookup(it) }
}
