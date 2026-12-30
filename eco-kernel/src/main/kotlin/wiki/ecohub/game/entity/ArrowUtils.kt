@file:JvmName("ArrowUtilsExtensions")

package wiki.ecohub.game.entity

import org.bukkit.entity.Arrow
import org.bukkit.inventory.ItemStack

/**
 * Utilities / API methods for arrows.
 */
object ArrowUtils {
    /**
     * Get the bow from an arrow.
     *
     * @param arrow The arrow.
     * @return The bow, or null if no bow.
     */
    @JvmStatic
    fun getBow(arrow: Arrow): ItemStack? {
        val values = arrow.getMetadata("shot-from")

        if (values.isEmpty()) {
            return null
        }

        return values.first().value() as? ItemStack
    }
}
