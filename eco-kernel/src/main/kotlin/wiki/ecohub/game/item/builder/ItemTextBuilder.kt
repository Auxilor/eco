package wiki.ecohub.game.item.builder

import java.util.function.Supplier

/**
 * Sets the name and lore of an item being built.
 */
interface ItemTextBuilder {
    /**
     * Set the item display name.
     *
     * @param name The name.
     * @return The builder.
     */
    fun setDisplayName(name: String): ItemBuilder

    /**
     * Set the item display name.
     *
     * @param name The name.
     * @return The builder.
     */
    fun setDisplayName(name: Supplier<out String?>): ItemBuilder

    /**
     * Add lore line.
     *
     * @param line The line.
     * @return The builder.
     */
    fun addLoreLine(line: String): ItemBuilder

    /**
     * Add lore line.
     *
     * @param line The line.
     * @return The builder.
     */
    fun addLoreLine(line: Supplier<out String?>): ItemBuilder

    /**
     * Add lore lines.
     *
     * @param lines The lines.
     * @return The builder.
     */
    fun addLoreLines(lines: List<String>): ItemBuilder

    /**
     * Add lore lines.
     *
     * @param lines The lines.
     * @return The builder.
     */
    fun addLoreLines(lines: Supplier<out List<String>?>): ItemBuilder
}
