package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.page.Page
import wiki.ecohub.modules.menus.page.PageBuilder
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.mask.FillerMask
import java.util.function.Function

/**
 * Places the slots, components and pages of a menu being built.
 */
interface MenuPagesBuilder : MenuEventsBuilder {
    /**
     * Set a slot.
     *
     * @param row    The row.
     * @param column The column.
     * @param slot   The slot.
     * @return The builder.
     */
    override fun setSlot(
        row: Int,
        column: Int,
        slot: Slot
    ): MenuBuilder = this.addComponent(row, column, slot)

    /**
     * Add a component.
     *
     * @param layer     The layer.
     * @param row       The row of the top left corner.
     * @param column    The column of the top left corner.
     * @param component The component.
     * @return The builder.
     */
    override fun addComponent(
        layer: Int,
        row: Int,
        column: Int,
        component: GUIComponent
    ): MenuBuilder

    /**
     * Add a component.
     *
     * @param row       The row of the top left corner.
     * @param column    The column of the top left corner.
     * @param component The component.
     * @return The builder.
     */
    override fun addComponent(
        row: Int,
        column: Int,
        component: GUIComponent
    ): MenuBuilder = this.addComponent(MenuLayer.MIDDLE, row, column, component)

    /**
     * Set the menu mask.
     *
     * @param mask The mask.
     * @return The builder.
     */
    override fun setMask(mask: FillerMask): MenuBuilder = this.addComponent(layer = MenuLayer.BACKGROUND, row = 1, column = 1, component = mask)

    /**
     * Add a page.
     *
     * @param page The page.
     * @return The builder.
     */
    fun addPage(page: Page): MenuBuilder = this.addComponent(layer = MenuLayer.UPPER, row = 1, column = 1, component = page)

    /**
     * Add a page.
     *
     * @param pageNumber The page number.
     * @param builder    The page builder.
     * @return The builder.
     */
    fun addPage(
        pageNumber: Int,
        builder: PageBuilder
    ): MenuBuilder = this.addPage(Page(pageNumber, (builder as MenuBuilder).build()))

    /**
     * Set the max pages.
     *
     * @param pages The max pages.
     * @return The builder.
     */
    fun maxPages(pages: Int): MenuBuilder = this.maxPages(Function { _ -> pages })

    /**
     * Set the max pages dynamically for a player.
     *
     * @param pages The function to get the max pages for a player.
     * @return The builder.
     */
    fun maxPages(pages: Function<Player, Int>): MenuBuilder = this.onRender { player, menu -> menu.setState(player, Page.MAX_PAGE_KEY, pages.apply(player)) }

    /**
     * Set the default page.
     *
     * @param page The page.
     * @return The builder.
     */
    fun defaultPage(page: Int): MenuBuilder = this.defaultPage(Function { _ -> page })

    /**
     * Set the default page dynamically for a player.
     *
     * @param page The function to get the default page for a player.
     * @return The builder.
     */
    fun defaultPage(page: Function<Player, Int>): MenuBuilder = this.onOpen { player, menu -> menu.setState(player, Page.PAGE_KEY, page.apply(player)) }
}
