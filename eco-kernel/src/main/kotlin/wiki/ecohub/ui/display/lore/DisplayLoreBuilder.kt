package wiki.ecohub.ui.display.lore

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import wiki.ecohub.ui.text.StringUtils
import java.util.Collections

/**
 * The lore of an item as display modules build it.
 *
 * @param lazyNodes The lines, not read until something asks for them or changes them.
 */
internal class DisplayLoreBuilder private constructor(private val lazyNodes: Lazy<MutableList<LoreNode>>) : DisplayLore {
    /**
     * The lines, in order.
     */
    private val currentNodes: MutableList<LoreNode> by lazyNodes

    /**
     * If the rendered lore matches the lore last read from or written to the item.
     */
    private var synced = false

    /**
     * Create a builder from nodes.
     *
     * @param nodes The nodes.
     */
    constructor(nodes: List<LoreNode>) : this(lazyOf(copyNodes(nodes)))

    override fun prepend(lines: List<ComponentLike>) {
        if (lines.isNotEmpty()) {
            this.currentNodes.addAll(0, toNodes(lines))
            this.synced = false
        }
    }

    override fun append(lines: List<ComponentLike>) {
        if (lines.isNotEmpty()) {
            this.currentNodes.addAll(toNodes(lines))
            this.synced = false
        }
    }

    /**
     * If the rendered lore matches the lore last read from or written to the item.
     *
     * @return If synced.
     */
    fun isSynced(): Boolean = this.synced

    /**
     * Mark the rendered lore as matching the lore on the item.
     */
    fun markSynced() {
        this.synced = true
    }

    override fun getForeignLines(): List<Component> {
        return this.currentNodes
            .filter { !it.display }
            .map { it.component }
    }

    /**
     * The nodes, in order.
     *
     * @return The nodes.
     */
    fun getNodes(): List<LoreNode> = this.currentNodes.toList()

    /**
     * The lore to put on the item.
     *
     * @param legacyPrefix If display lines should start with the legacy prefix.
     * @return The lore.
     */
    fun render(legacyPrefix: Boolean): List<Component> {
        return this.currentNodes
            .map { if (it.display) DisplayLines.mark(it.component, legacyPrefix) else it.component }
    }

    /**
     * The positions of display lines in the rendered lore.
     *
     * @return The indices.
     */
    fun getDisplayIndices(): IntArray {
        if (!this.lazyNodes.isInitialized()) {
            return IntArray(0)
        }

        return this.currentNodes.indices
            .filter { this.currentNodes[it].display }
            .toIntArray()
    }

    /**
     * Remove display lines that a failed revert left behind as foreign lines.
     *
     * A foreign line that starts with the legacy prefix and reads the same as a display
     * line is a leftover copy, and one is removed for each display line that matches it. Lines
     * without the prefix belong to other plugins and are never removed.
     */
    fun removeStaleLines() {
        if (!this.lazyNodes.isInitialized()) {
            return
        }

        val hasDisplayLine = this.currentNodes.any { it.display }
        val mayHaveLegacyLine = this.currentNodes.any { !it.display && DisplayLines.mayStartWithLegacyPrefix(it.component) }

        if (!hasDisplayLine || !mayHaveLegacyLine) {
            return
        }

        val displayCounts = HashMap<String, Int>()

        for (node in this.currentNodes) {
            if (node.display) {
                displayCounts.merge(StringUtils.toLegacy(node.component), 1) { first, second -> first + second }
            }
        }

        val iterator = this.currentNodes.iterator()

        while (iterator.hasNext()) {
            val content = legacyDisplayContent(iterator.next()) ?: continue
            val remaining = displayCounts.getOrDefault(content, 0)

            if (remaining > 0) {
                iterator.remove()
                displayCounts[content] = remaining - 1
                this.synced = false
            }
        }
    }

    private fun legacyDisplayContent(node: LoreNode): String? {
        if (node.display || !DisplayLines.mayStartWithLegacyPrefix(node.component)) {
            return null
        }

        val legacy = StringUtils.toLegacy(node.component)

        return legacy.takeIf { it.startsWith(DisplayLines.LEGACY_PREFIX) }?.substring(DisplayLines.LEGACY_PREFIX.length)
    }

    /**
     * Static members of [DisplayLoreBuilder].
     */
    companion object {
        /**
         * Create a builder from lore that no module has touched yet.
         *
         * @param lore The lore.
         * @return The builder.
         */
        @JvmStatic
        fun ofForeign(lore: List<Component>): DisplayLoreBuilder = ofForeign { lore }

        /**
         * Create a builder from lore that no module has touched yet, reading it only if a module
         * asks for the lines or changes them.
         *
         * @param readLore Reads the lore.
         * @return The builder.
         */
        @JvmStatic
        fun ofForeign(readLore: () -> List<Component>): DisplayLoreBuilder {
            val builder = DisplayLoreBuilder(lazy { copyNodes(readLore().map { LoreNode.foreign(it) }) })
            builder.markSynced()
            return builder
        }

        private fun copyNodes(nodes: List<LoreNode>): MutableList<LoreNode> = Collections.synchronizedList(ArrayList(nodes))

        private fun toNodes(lines: List<ComponentLike>): List<LoreNode> = lines.map { LoreNode.display(it.asComponent()) }
    }
}
