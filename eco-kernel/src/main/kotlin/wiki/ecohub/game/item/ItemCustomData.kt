package wiki.ecohub.game.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.LookupArgParser

/**
 * The component holding plugin data, including the persistent data container.
 */
private const val CUSTOM_DATA_COMPONENT = "minecraft:custom_data"

/**
 * Checks for whether a lookup string keeps the custom data of an item, and the SNBT
 * used when it doesn't.
 */
internal object ItemCustomData {
    /**
     * Get an ItemStack as SNBT on one line.
     *
     * @param itemStack The ItemStack.
     * @return The SNBT.
     */
    fun toCompactSNBT(itemStack: ItemStack): String = compact(itemStack.toSNBT())

    /**
     * Remove the whitespace from SNBT, other than inside strings.
     */
    private fun compact(snbt: String): String {
        val builder = StringBuilder(snbt.length)
        var quote = 0.toChar()
        var escaped = false

        for (character in snbt) {
            if (quote == 0.toChar() && character.isWhitespace()) {
                continue
            }

            builder.append(character)

            if (quote == 0.toChar()) {
                quote = if (character == '"' || character == '\'') character else 0.toChar()
            } else if (escaped) {
                escaped = false
            } else if (character == '\\') {
                escaped = true
            } else if (character == quote) {
                quote = 0.toChar()
            }
        }

        return builder.toString()
    }

    /**
     * Get if a lookup string keeps the custom data of an ItemStack, and everything the
     * argument parsers applied to it.
     *
     * @param lookup    The lookup string.
     * @param itemStack The ItemStack.
     * @param parsers   The argument parsers.
     * @return If the item from the lookup string resolves, every parser keeps what it applied,
     *         and every key of the custom data is on it.
     */
    fun isKeptBy(lookup: String, itemStack: ItemStack, parsers: Iterable<LookupArgParser>): Boolean {
        val resolved = try {
            Items.lookup(lookup).getItem()
        } catch (_: RuntimeException) {
            return false
        }

        if (parsers.any { !it.isKeptBy(itemStack, resolved) }) {
            return false
        }

        val expected = itemStack.getComponent(CUSTOM_DATA_COMPONENT) ?: return true

        return !resolved.type.isAir && containsKeys(resolved.getComponent(CUSTOM_DATA_COMPONENT), expected)
    }

    /**
     * Only keys are compared, as the values of custom data can change per stack, like the
     * uses left on an item.
     */
    private fun containsKeys(actual: Any?, expected: Any?): Boolean {
        if (expected !is Map<*, *>) {
            return actual != null
        }

        if (actual !is Map<*, *>) {
            return false
        }

        return expected.all { (key, value) ->
            actual.containsKey(key) && containsKeys(actual = actual[key], expected = value)
        }
    }
}
