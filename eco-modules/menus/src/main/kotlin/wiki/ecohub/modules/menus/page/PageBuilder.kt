package wiki.ecohub.modules.menus.page

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuLayer
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.mask.FillerMask
import java.util.function.BiConsumer

/**
 * Builder to create pages.
 */
interface PageBuilder {
    /**
     * Get the amount of rows.
     *
     * @return The amount of rows.
     */
    fun getRows(): Int

    /**
     * Get the amount of columns.
     *
     * @return The amount of columns.
     */
    fun getColumns(): Int

    /**
     * Set a slot.
     *
     * @param row    The row.
     * @param column The column.
     * @param slot   The slot.
     * @return The builder.
     */
    fun setSlot(
        row: Int,
        column: Int,
        slot: Slot
    ): PageBuilder = this.addComponent(row, column, slot)

    /**
     * Add a component.
     *
     * @param layer     The layer, see [MenuLayer] for constants.
     * @param row       The row of the top left corner.
     * @param column    The column of the top left corner.
     * @param component The component.
     * @return The builder.
     */
    fun addComponent(
        layer: Int,
        row: Int,
        column: Int,
        component: GUIComponent
    ): PageBuilder

    /**
     * Add a component.
     *
     * @param row       The row of the top left corner.
     * @param column    The column of the top left corner.
     * @param component The component.
     * @return The builder.
     */
    fun addComponent(
        row: Int,
        column: Int,
        component: GUIComponent
    ): PageBuilder = this.addComponent(MenuLayer.MIDDLE, row, column, component)

    /**
     * Set the menu mask.
     *
     * @param mask The mask.
     * @return The builder.
     */
    fun setMask(mask: FillerMask): PageBuilder = this.addComponent(layer = MenuLayer.BACKGROUND, row = 1, column = 1, component = mask)

    /**
     * Set the action to run on render.
     *
     * @param action The action.
     * @return The builder.
     */
    fun onRender(action: BiConsumer<Player, Menu>): PageBuilder
}
