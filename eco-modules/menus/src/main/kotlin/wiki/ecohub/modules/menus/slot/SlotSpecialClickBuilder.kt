package wiki.ecohub.modules.menus.slot

import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import java.util.function.BiConsumer

/**
 * Sets what a slot being built does on a shift click or middle click.
 */
interface SlotSpecialClickBuilder : SlotClickBuilder {
    /**
     * Set click handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onShiftLeftClick(action: BiConsumer<InventoryClickEvent, Slot>): SlotBuilder = onShiftLeftClick(SlotHandler { event, slot, _ -> action.accept(event, slot) })

    /**
     * Set click handler.
     *
     * @param handler The handler.
     * @return The builder.
     */
    fun onShiftLeftClick(handler: SlotHandler): SlotBuilder = onClick(ClickType.SHIFT_LEFT, handler)

    /**
     * Set click handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onShiftRightClick(action: BiConsumer<InventoryClickEvent, Slot>): SlotBuilder = onShiftRightClick(SlotHandler { event, slot, _ -> action.accept(event, slot) })

    /**
     * Set click handler.
     *
     * @param handler The handler.
     * @return The builder.
     */
    fun onShiftRightClick(handler: SlotHandler): SlotBuilder = onClick(ClickType.SHIFT_RIGHT, handler)

    /**
     * Set click handler.
     *
     * @param action The handler.
     * @return The builder.
     */
    fun onMiddleClick(action: BiConsumer<InventoryClickEvent, Slot>): SlotBuilder = onMiddleClick(SlotHandler { event, slot, _ -> action.accept(event, slot) })

    /**
     * Set click handler.
     *
     * @param handler The handler.
     * @return The builder.
     */
    fun onMiddleClick(handler: SlotHandler): SlotBuilder = onClick(ClickType.MIDDLE, handler)
}
