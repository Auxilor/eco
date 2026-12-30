package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player

/**
 * Handles menu events.
 *
 * @param T The type of event to handle.
 * @constructor Create a new menu event handler.
 * @param eventClass The class of event to handle.
 */
abstract class MenuEventHandler<T : MenuEvent> protected constructor(
    /**
     * The class of the event.
     */
    private val eventClass: Class<T>
) {
    /**
     * Performs this operation on the given arguments.
     *
     * @param player The player.
     * @param menu   The menu.
     * @param event  The event.
     */
    abstract fun handle(
        player: Player,
        menu: Menu,
        event: T
    )

    /**
     * Get if this handler can handle a certain event.
     *
     * @param menuEvent The event.
     * @return If the event can be handled.
     */
    open fun canHandleEvent(menuEvent: MenuEvent): Boolean = eventClass.isAssignableFrom(menuEvent.javaClass)
}
