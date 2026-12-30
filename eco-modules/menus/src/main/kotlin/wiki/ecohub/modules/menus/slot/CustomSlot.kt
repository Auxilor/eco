package wiki.ecohub.modules.menus.slot

import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu

/**
 * Base class for custom slot implementations.
 *
 * Implementations must call [init] with the slot to delegate to,
 * otherwise every delegating method will throw [IllegalStateException].
 *
 * @constructor Create a new custom slot.
 */
open class CustomSlot protected constructor() : Slot {
    /**
     * The internal slot to delegate to.
     */
    private var delegate: Slot? = null

    /**
     * Initialize the slot with the delegate.
     *
     * @param slot The slot to delegate to.
     */
    protected open fun init(slot: Slot) {
        this.delegate = slot
    }

    final override fun getItemStack(player: Player): ItemStack = checkNotNull(delegate) { "Custom Slot was not initialized!" }.getItemStack(player)

    final override fun isCaptive(
        player: Player,
        menu: Menu
    ): Boolean = checkNotNull(delegate) { "Custom Slot was not initialized!" }.isCaptive(player, menu)

    final override fun isAllowedCaptive(
        player: Player,
        menu: Menu,
        itemStack: ItemStack?
    ): Boolean = checkNotNull(delegate) { "Custom Slot was not initialized!" }.isAllowedCaptive(player, menu, itemStack)

    final override fun isCaptiveFromEmpty(): Boolean = checkNotNull(delegate) { "Custom Slot was not initialized!" }.isCaptiveFromEmpty()

    final override fun getActionableSlot(
        player: Player,
        menu: Menu
    ): Slot = checkNotNull(delegate)

    override fun shouldRenderOnClick(clickType: ClickType): Boolean = checkNotNull(delegate) { "Custom Slot was not initialized!" }.shouldRenderOnClick(clickType)

    final override fun getRows(): Int = super.getRows()

    final override fun getColumns(): Int = super.getColumns()

    final override fun getSlotAt(
        row: Int,
        column: Int
    ): Slot = super.getSlotAt(row, column)
}
