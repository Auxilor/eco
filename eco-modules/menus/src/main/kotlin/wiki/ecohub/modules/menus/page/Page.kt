package wiki.ecohub.modules.menus.page

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.menu.MergedStateMenu
import wiki.ecohub.modules.menus.slot.Slot

/**
 * A page is a component representing another menu.
 * This allows full component support in pagination.
 *
 * @constructor Create a new page.
 * @property pageNumber The page number.
 * @param page       The base menu.
 */
class Page(
    /**
     * The page number.
     */
    val pageNumber: Int,

    /**
     * The base menu.
     */
    private val page: Menu
) : GUIComponent {
    /**
     * The delegate menu.
     */
    private var delegate: Menu? = null

    /**
     * The rows for the page to have.
     */
    private var rows = 6

    /**
     * The columns for the page to have.
     */
    private var columns = 9

    override fun getSlotAt(
        row: Int,
        column: Int,
        player: Player,
        menu: Menu
    ): Slot? {
        if (menu.getPage(player) != pageNumber) {
            return null
        }

        if (delegate == null) {
            delegate = MergedStateMenu(base = page, additional = menu)
        }

        return page.getSlot(row, column, player)
    }

    override fun init(
        maxRows: Int,
        maxColumns: Int
    ) {
        this.rows = maxRows
        this.columns = maxColumns
    }

    override fun getRows(): Int = rows

    override fun getColumns(): Int = columns

    /**
     * State keys and helpers for paged menus.
     */
    companion object {
        /**
         * The Menu state key for the current page.
         */
        const val PAGE_KEY = "page"

        /**
         * The Menu state key for the amount of pages.
         */
        const val MAX_PAGE_KEY = "max_page"

        /**
         * Create a new page builder.
         *
         * @param context The context to create the page for.
         * @return The page builder.
         */
        @JvmStatic
        fun builder(context: MenuBuilder): PageBuilder = Menu.builder(context.getRows())
    }
}
