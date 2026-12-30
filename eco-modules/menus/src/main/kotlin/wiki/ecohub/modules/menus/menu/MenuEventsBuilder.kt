package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryCloseEvent
import wiki.ecohub.modules.menus.page.PageBuilder
import java.util.function.BiConsumer
import java.util.function.Consumer

/**
 * Sets what a menu being built does when it is opened, rendered or closed.
 */
interface MenuEventsBuilder : PageBuilder {
    /**
     * Add a menu close handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onClose(action: Consumer<InventoryCloseEvent>): MenuBuilder = this.onClose(CloseHandler { event, _ -> action.accept(event) })

    /**
     * Add a menu close handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onClose(action: CloseHandler): MenuBuilder

    /**
     * Add a menu open handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onOpen(action: OpenHandler): MenuBuilder

    /**
     * Add an action to run on render.
     *
     * @param action The action.
     * @return The builder.
     */
    override fun onRender(action: BiConsumer<Player, Menu>): MenuBuilder
}
