package wiki.ecohub.modules.menus

import org.bukkit.entity.Player
import org.bukkit.event.Listener
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.menus.drag.DragAndDropShellListener
import wiki.ecohub.modules.menus.helper.openMenu
import wiki.ecohub.modules.menus.listener.GUIListener
import wiki.ecohub.modules.menus.listener.GUIQuitListener
import wiki.ecohub.provider.ui.MenuProvider

/**
 * The menu (GUI) API, bundled as a module.
 *
 * A [MenuProvider] too, registered when the module loads, so eco knows when a player has a menu open.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class MenusModule(context: ExtensionContext) : Extension(context), MenuProvider {
    override fun hasOpenMenu(player: Player): Boolean = player.openMenu != null

    override fun getListeners(): Collection<Listener> = listOf(
        DragAndDropShellListener(),
        GUIListener(plugin),
        GUIQuitListener
    )
}
