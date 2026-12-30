package wiki.ecohub.modules.menus.slot

import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import java.util.function.BiConsumer

/**
 * Sets what a slot being built does when it is clicked.
 */
interface SlotClickBuilder {
    /**
     * Set click handler.
     *
     * @param type    The click type.
     * @param handler The handler.
     * @return The builder.
     */
    fun onClick(
        type: ClickType,
        handler: SlotHandler
    ): SlotBuilder

    /**
     * Set click handler.
     *
     * @param type   The click type.
     * @param action The handler.
     * @return The builder.
     */
    fun onClick(
        type: ClickType,
        action: BiConsumer<InventoryClickEvent, Slot>
    ): SlotBuilder = onClick(type, SlotHandler { event, slot, _ -> action.accept(event, slot) })

    /**
     * Set click handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onLeftClick(action: BiConsumer<InventoryClickEvent, Slot>): SlotBuilder = onLeftClick(SlotHandler { event, slot, _ -> action.accept(event, slot) })

    /**
     * Set click handler.
     *
     * @param handler The handler.
     * @return The builder.
     */
    fun onLeftClick(handler: SlotHandler): SlotBuilder = onClick(ClickType.LEFT, handler)

    /**
     * Set click handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onRightClick(action: BiConsumer<InventoryClickEvent, Slot>): SlotBuilder = onRightClick(SlotHandler { event, slot, _ -> action.accept(event, slot) })

    /**
     * Set click handler.
     *
     * @param handler The handler.
     * @return The builder.
     */
    fun onRightClick(handler: SlotHandler): SlotBuilder = onClick(ClickType.RIGHT, handler)
}
