package wiki.ecohub.game.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.Eco
import wiki.ecohub.game.item.lookup.TestableItem
import java.util.function.Predicate

/**
 * A custom item has 3 components.
 *
 * - The key to identify it
 * - The test to check if any item is this custom item
 * - The actual custom item [ItemStack]
 *
 * @constructor Create a new custom item.
 * @param key  The item key.
 * @param test The test.
 * @param item The example ItemStack.
 */
open class CustomItem(
    /**
     * The key.
     */
    private val key: NamespacedKey,

    /**
     * The test for ItemStacks to pass.
     */
    private val test: Predicate<ItemStack>,

    /**
     * Example Item: what the user should see.
     */
    private val item: ItemStack
) : TestableItem {
    /**
     * Implementation notes:
     * - `Eco.get().getEcoPlugin().scheduler.global().runLater(`: This runs the next tick, because it's very likely that the test can't return true
     *   immediately after due to registration order; so eco waits until the item should be
     *   working in order to check.
     */
    init {
        Eco.get().getEcoPlugin().scheduler.global().runLater({
            if (!matches(getItem())) {
                Eco.get().getEcoPlugin().getLogger().severe("Item with key $key is invalid!")
            }
        }, 1)
    }

    override fun matches(itemStack: ItemStack?): Boolean {
        if (itemStack == null) {
            return false
        }

        return test.test(itemStack)
    }

    override fun getItem(): ItemStack = item.clone()

    /**
     * Register the item.
     */
    open fun register() {
        Items.registerCustom(this.getKey(), this)
    }

    /**
     * Get the key.
     *
     * @return The key.
     */
    open fun getKey(): NamespacedKey = this.key
}
