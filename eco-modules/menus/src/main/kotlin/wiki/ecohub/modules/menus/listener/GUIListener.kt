package wiki.ecohub.modules.menus.listener

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.inventory.PlayerInventory
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.asRenderedInventory
import wiki.ecohub.modules.menus.helper.getMenu
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.player
import wiki.ecohub.modules.menus.helper.renderedInventory
import wiki.ecohub.modules.menus.helper.shiftClickDestinations
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.menu.EcoMenu
import wiki.ecohub.modules.menus.menu.MenuHandler
import wiki.ecohub.modules.menus.menu.MenuUtils
import wiki.ecohub.modules.menus.slot.EcoSlot
import wiki.ecohub.modules.menus.slot.Slot

/**
 * Handles clicks, drags, shift-clicks, closes and held-item changes for eco menus.
 *
 * @param plugin The plugin, used to schedule re-renders and inventory cleanup.
 */
class GUIListener(private val plugin: EcoPlugin) : Listener {
    // Prevents StackOverflow exceptions with poorly implemented custom slots.
    private val depthLimit = 32

    // Implementation notes:
    // - `if (depth == 0)`: Always cancel on first depth to prevent bugs with custom slot implementations.
    private fun Slot.handle(
        player: Player,
        event: InventoryClickEvent,
        menu: EcoMenu,
        depth: Int = 0
    ) {
        if (depth == 0) {
            event.isCancelled = true
        }

        if (depth >= depthLimit) {
            return
        }

        val delegate = this.getActionableSlot(player, menu)

        if (delegate is EcoSlot) {
            delegate.handleInventoryClick(event, menu)

            if (delegate.shouldRenderOnClick(event.click)) {
                player.renderActiveMenu()
            }
        } else if (delegate === this) {
            return
        } else {
            delegate.handle(player, event, menu, depth + 1)
        }
    }

    /**
     * Run the clicked slot's handler when a player clicks inside a menu.
     *
     * The click is always cancelled first; slots that delegate to another slot are followed up to 32 levels deep.
     *
     * @param event The click event.
     */
    @EventHandler(
        priority = EventPriority.HIGH
    )
    fun handleSlotClick(event: InventoryClickEvent) {
        val rendered = event.clickedInventory?.asRenderedInventory() ?: return

        val player = event.whoClicked as? Player ?: return

        val menu = rendered.menu

        val (row, column) = MenuUtils.convertSlotToRowColumn(slot = event.slot, columns = menu.getColumns())

        menu.getSlot(row, column, player).handle(player, event, menu)
    }

    /**
     * Allow a drag across a menu only if every slot it touches is captive and accepts the dragged item.
     *
     * @param event The drag event.
     */
    @EventHandler(
        priority = EventPriority.HIGH
    )
    fun handleSlotClick(event: InventoryDragEvent) {
        val rendered = event.view.topInventory.asRenderedInventory() ?: return

        val player = event.whoClicked as? Player ?: return

        val menu = rendered.menu

        val slots = event.inventorySlots

        for (slotID in slots) {
            val (row, column) = MenuUtils.convertSlotToRowColumn(slot = slotID, columns = menu.getColumns())

            val slot = menu.getSlot(row, column, player)

            if (slot.isCaptive(player, menu)) {
                if (!slot.isAllowedCaptive(player, menu, event.oldCursor)) {
                    event.isCancelled = true
                } else {
                    player.renderActiveMenu()
                }
            } else {
                event.isCancelled = true
            }
        }
    }

    /**
     * Allow a shift-click from the player inventory into a menu only if every destination slot is captive and accepts the item.
     *
     * @param event The click event.
     */
    @EventHandler(
        priority = EventPriority.HIGH
    )
    fun handleShiftClick(event: InventoryClickEvent) {
        if (!event.isShiftClick) {
            return
        }

        val player = event.whoClicked as? Player ?: return

        val inv = player.openInventory.topInventory

        if (inv == event.clickedInventory) {
            return
        }

        val menu = inv.getMenu() ?: return

        val item = event.currentItem ?: return

        val destinations = inv.shiftClickDestinations(item)

        val allowed = destinations.isNotEmpty() && destinations.all { slotID ->
            val (row, column) = MenuUtils.convertSlotToRowColumn(slot = slotID, columns = menu.getColumns())
            val slot = menu.getSlot(row, column, player)
            slot.isCaptive(player, menu) && slot.isAllowedCaptive(player, menu, item)
        }

        if (allowed) {
            player.renderActiveMenu()
        } else {
            event.isCancelled = true
        }
    }

    /**
     * Refresh the menu, run its close handlers and unregister the inventory on the next tick.
     *
     * @param event The close event.
     */
    @EventHandler(priority = EventPriority.HIGH)
    fun handleClose(event: InventoryCloseEvent) {
        val menu = event.inventory.getMenu() as? EcoMenu ?: return

        menu.refresh(event.player as Player)

        menu.handleClose(event)

        plugin.scheduler.global().run { MenuHandler.unregisterInventory(event.inventory) }
    }

    /**
     * Stop a player changing their held item while a menu is open, unless the menu allows it.
     *
     * When the menu allows it, the menu is re-rendered instead.
     *
     * @param event The held item event.
     */
    @EventHandler(
        priority = EventPriority.HIGHEST
    )
    fun preventNumberKey(event: PlayerItemHeldEvent) {
        val player = event.player

        val rendered = player.renderedInventory ?: return

        if (rendered.menu.allowsChangingHeldItem()) {
            player.renderActiveMenu()
            return
        }

        event.isCancelled = true
    }

    /**
     * Stop a player clicking their held item slot while a menu is open, unless the menu allows it.
     *
     * @param event The click event.
     */
    @EventHandler(
        priority = EventPriority.HIGHEST
    )
    fun preventMovingHeld(event: InventoryClickEvent) {
        val player = event.player

        val rendered = player.renderedInventory ?: return

        if (rendered.menu.allowsChangingHeldItem()) {
            return
        }

        if (event.clickedInventory !is PlayerInventory) {
            return
        }

        if (event.slot == player.inventory.heldItemSlot) {
            event.isCancelled = true
        }
    }

    /**
     * Stop a player changing their held item while a menu is open, unless the menu allows it.
     *
     * Runs at low priority, so later listeners see the event already cancelled.
     *
     * @param event The held item event.
     */
    @EventHandler(
        priority = EventPriority.LOW
    )
    fun preventNumberKey2(event: PlayerItemHeldEvent) {
        val player = event.player

        val rendered = player.renderedInventory ?: return

        if (rendered.menu.allowsChangingHeldItem()) {
            return
        }

        event.isCancelled = true
    }

    /**
     * Stop number-key swaps involving the held item or the player inventory while a menu is open, unless the menu allows it.
     *
     * @param event The click event.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun preventNumberKey(event: InventoryClickEvent) {
        val player = event.player

        if (event.click != ClickType.NUMBER_KEY) {
            return
        }

        val rendered = player.renderedInventory ?: return

        if (rendered.menu.allowsChangingHeldItem()) {
            return
        }

        if (event.hotbarButton == player.inventory.heldItemSlot) {
            event.isCancelled = true
        }

        if (event.clickedInventory is PlayerInventory) {
            event.isCancelled = true
        }
    }

    /**
     * Cancel collect-to-cursor clicks while a menu is open, to stop players pulling items out of the menu.
     *
     * @param event The click event.
     */
    @EventHandler
    fun temporaryExploitPatch(event: InventoryClickEvent) {
        if (event.player.renderedInventory == null) {
            return
        }

        if (event.action == InventoryAction.COLLECT_TO_CURSOR) {
            event.isCancelled = true
        }
    }

    private fun Player.renderActiveMenu() {
        val rendered = this.renderedInventory ?: return

        rendered.render()
        plugin.scheduler.onEntity(this).run { rendered.render() }
    }
}
