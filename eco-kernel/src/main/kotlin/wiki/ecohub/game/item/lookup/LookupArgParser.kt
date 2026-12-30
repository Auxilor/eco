package wiki.ecohub.game.item.lookup

import org.bukkit.inventory.ItemStack
import java.util.function.Predicate

/**
 * An argument parser should generate the predicate as well
 * as modify the item for [TestableItem.getItem].
 */
interface LookupArgParser {
    /**
     * Parse the arguments.
     *
     * @param args The arguments.
     * @param item The item to modify.
     * @return The predicate test to apply to the modified item, or null if none of the
     *         arguments applied to this parser.
     */
    fun parseArguments(
        args: Array<out String>,
        item: ItemStack
    ): Predicate<ItemStack>?

    /**
     * Serialize the item back to a string.
     *
     * @param item The item.
     * @return The string, or null if not required.
     */
    fun serializeBack(item: ItemStack): String? = null

    /**
     * Get if a lookup string keeps what this parser applied to an item.
     *
     * @param original The item the lookup string was made from.
     * @param resolved The item the lookup string resolves to.
     * @return If the resolved item keeps what this parser applied to the original.
     */
    fun isKeptBy(original: ItemStack, resolved: ItemStack): Boolean = true
}
