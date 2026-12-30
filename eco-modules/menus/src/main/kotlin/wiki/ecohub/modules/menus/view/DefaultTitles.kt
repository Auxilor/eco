package wiki.ecohub.modules.menus.view

import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.MenuType
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.Prerequisite

/**
 * The title to give a view of this type when none is set, or null where the server fills in its
 * own. Spigot, and Paper before 1.21.4, have no default and refuse to build a view without a title.
 */
internal val MenuType.defaultTitle: String?
    @Suppress("DEPRECATION")
    get() = if (Platform.current.isPaper && Prerequisite.hasVersion(major = 1, minor = 21, patch = 4).isMet) {
        null
    } else {
        InventoryType.entries.firstOrNull { it.menuType == this }?.defaultTitle.orEmpty()
    }
