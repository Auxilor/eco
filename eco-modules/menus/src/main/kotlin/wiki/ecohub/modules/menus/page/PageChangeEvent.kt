package wiki.ecohub.modules.menus.page

import wiki.ecohub.modules.menus.menu.MenuEvent

/**
 * Represents a page change.
 *
 * @property newPage The new page.
 * @property oldPage The old page.
 */
data class PageChangeEvent(
    val newPage: Int,
    val oldPage: Int
) : MenuEvent
