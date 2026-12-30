package wiki.ecohub.modules.menus.menu

/**
 * The type of menu.
 *
 * @constructor Create a new menu type.
 * @property columns     The number of columns.
 * @property defaultRows The default number of rows.
 */
enum class MenuType(
    /**
     * The amount of columns.
     */
    val columns: Int,

    /**
     * The default amount of rows.
     */
    val defaultRows: Int
) {
    /**
     * Normal menu (1x9, 2x9, 3x9, etc).
     */
    NORMAL(columns = 9, defaultRows = 6),

    /**
     * Dispenser menu (3x3).
     */
    DISPENSER(columns = 3, defaultRows = 3)
}
