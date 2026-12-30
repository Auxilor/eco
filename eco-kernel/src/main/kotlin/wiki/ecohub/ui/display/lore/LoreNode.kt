package wiki.ecohub.ui.display.lore

import net.kyori.adventure.text.Component

/**
 * A lore line, and whether eco's display owns it.
 *
 * @property component The line. Display lines hold their content without marker or prefix.
 * @property display   If the line was added by a display module.
 */
data class LoreNode(
    val component: Component,
    val display: Boolean
) {
    /**
     * Static members of [LoreNode].
     */
    companion object {
        /**
         * A line eco did not write.
         *
         * @param component The line.
         * @return The node.
         */
        @JvmStatic
        fun foreign(component: Component): LoreNode = LoreNode(component, false)

        /**
         * A line added by a display module.
         *
         * @param component The line content.
         * @return The node.
         */
        @JvmStatic
        fun display(component: Component): LoreNode = LoreNode(component, true)
    }
}
