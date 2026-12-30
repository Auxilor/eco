package wiki.ecohub.ui.display.lore

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike

/**
 * The lore of an item being displayed.
 *
 * Lines added here are owned by eco's display: they are marked, removed again on revert, and
 * never mistaken for another plugin's lore. Lines from other plugins are kept exactly as they
 * were.
 */
interface DisplayLore {
    /**
     * Add lines above the current lore.
     *
     * @param lines The lines.
     */
    fun prepend(lines: List<ComponentLike>)

    /**
     * Add lines below the current lore.
     *
     * @param lines The lines.
     */
    fun append(lines: List<ComponentLike>)

    /**
     * The lines that were not added by display modules.
     *
     * @return The lines.
     */
    fun getForeignLines(): List<Component>
}
