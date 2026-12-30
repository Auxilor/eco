package wiki.ecohub.modules.menus.slot.mask

import org.bukkit.Material
import wiki.ecohub.game.item.lookup.MaterialTestableItem

/**
 * Mask materials store a set of materials which can be accessed by
 * a [FillerMask].
 *
 * @param materials The materials.
 */
@Deprecated("Use MaskItems instead.")
class MaskMaterials(vararg materials: Material) {
    /**
     * The materials.
     */
    private val materials: Array<out Material> = materials

    /**
     * Get the materials.
     *
     * @return The materials.
     */
    fun materials(): Array<out Material> = materials

    /**
     * Convert this to [MaskItems].
     *
     * @return The mask items.
     */
    fun toMaskItems(): MaskItems = MaskItems(materials.map { MaterialTestableItem(it) })
}
