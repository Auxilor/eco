package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.slot.Slot
import java.util.Collections

/**
 * The components of a menu, by layer and position.
 *
 * Higher layers are checked first.
 */
class LayeredComponents {
    private val layers: MutableMap<Int, Map<GUIPosition, List<OffsetComponent>>> = Collections.synchronizedMap(mutableMapOf())
    private var sortedLayerKeys = emptyList<Int>()

    /**
     * Get the slot at a position from the highest layer that provides one.
     *
     * @param row The row.
     * @param column The column.
     * @param player The player, or null for the player-independent slot.
     * @param menu The menu.
     * @return The slot, or an empty filler slot if no component provides one.
     */
    fun getSlotAt(row: Int, column: Int, player: Player?, menu: Menu): Slot {
        val guiPosition = GUIPosition(row, column)

        return sortedLayerKeys.firstNotNullOfOrNull { layer ->
            layers[layer]?.get(guiPosition)?.firstNotNullOfOrNull { it.slotFor(player, menu) }
        } ?: emptyFillerSlot
    }

    private fun OffsetComponent.slotFor(player: Player?, menu: Menu): Slot? = if (player == null) {
        component.getSlotAt(row = rowOffset, column = columnOffset)
    } else {
        component.getSlotAt(row = rowOffset, column = columnOffset, player, menu)
    }

    /**
     * Add a component at a position in a layer.
     *
     * @param layer The layer.
     * @param position The menu position.
     * @param component The component and its offset.
     */
    fun addOffsetComponent(layer: Int, position: GUIPosition, component: OffsetComponent) {
        val inLayer = layers[layer]?.toMutableMap() ?: mutableMapOf()
        val atPosition = inLayer[position]?.toMutableList() ?: mutableListOf()
        atPosition.add(component)
        inLayer[position] = atPosition
        layers[layer] = inLayer
        sortedLayerKeys = layers.keys.sortedDescending()
    }
}
