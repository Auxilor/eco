package wiki.ecohub.rules.condition

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.filterNotEmpty
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * A condition met when the entity has any of `items` (or `item`) in the places [getItems]
 * returns.
 *
 * @param id The condition ID.
 */
abstract class ItemCondition(id: String) : Condition<Collection<TestableItem>>(id) {
    override val arguments = arguments {
        require(
            listOf("items", "item"),
            "You must specify the items!",
            description = "The item(s) to check for.",
            type = ArgType.ITEM_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: Collection<TestableItem>
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return false

        return getItems(entity)
            .filterNotEmpty()
            .any { compileData.any { test -> test.matches(it) } }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Collection<TestableItem> {
        return config.getStrings(pluralPath = "items", singularPath = "item")
            .asSequence()
            .filter { it.isNotBlank() }
            .map { Items.lookup(it) }
            .filterNot { it is EmptyTestableItem }
            .toList()
    }

    /**
     * Get the items to check.
     *
     * @param entity The entity.
     * @return The items, which may include null or empty stacks.
     */
    abstract fun getItems(entity: LivingEntity): Collection<ItemStack?>
}
