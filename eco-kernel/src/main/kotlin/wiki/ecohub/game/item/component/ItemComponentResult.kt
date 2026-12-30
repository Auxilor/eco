package wiki.ecohub.game.item.component

import org.bukkit.inventory.ItemStack

/**
 * The result of applying data components to an item.
 *
 * Components are applied independently, so an invalid component does not stop
 * the valid ones from being applied: the item is always returned, and anything
 * that could not be applied is described in [errors].
 *
 * @constructor Create a new component result.
 * @property item   The item with the components applied.
 * @param errors The components that could not be applied.
 */
class ItemComponentResult(
    /**
     * The item with the components applied.
     */
    val item: ItemStack,
    errors: List<String>
) {
    /**
     * The components that could not be applied, as human-readable messages.
     *
     * Each message names the component and why it was rejected, for example
     * `minecraft:food: invalid value`. Empty if every component was applied.
     */
    val errors: List<String> = errors.toList()

    /**
     * If every component was applied (there were no errors).
     */
    val isSuccessful: Boolean
        get() = this.errors.isEmpty()
}
