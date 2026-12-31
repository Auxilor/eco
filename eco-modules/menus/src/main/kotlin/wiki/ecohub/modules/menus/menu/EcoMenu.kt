package wiki.ecohub.modules.menus.menu

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.helper.removeForcedRenderedInventory
import wiki.ecohub.modules.menus.helper.renderedInventory
import wiki.ecohub.modules.menus.component.GUIComponent
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.mask.FillerSlot

/**
 * The default [Menu] implementation, built by [EcoMenuBuilder].
 *
 * Per-player state and captive items live on the player's [RenderedInventory].
 *
 * @param rows The number of rows.
 * @param columns The number of columns.
 * @param components The components, by layer.
 * @param title The title, which may contain `%page%`, `%max_page%` and placeholders of the viewer.
 * @param onClose Handlers run when the menu is closed.
 * @param onRender Handlers run on every render.
 * @param onOpen Handlers run when the menu is opened.
 * @param menuEventHandlers Handlers for menu events.
 * @param allowsChangingHeldItem If players can change their held item while the menu is open.
 */
@Suppress("UNCHECKED_CAST")
class EcoMenu(
    private val rows: Int,
    private val columns: Int,
    private val components: LayeredComponents,
    private val title: String,
    private val onClose: List<CloseHandler>,
    private val onRender: List<(Player, Menu) -> Unit>,
    private val onOpen: List<OpenHandler>,
    private val menuEventHandlers: List<MenuEventHandler<*>>,
    private val allowsChangingHeldItem: Boolean
) : Menu {
    private fun getPossiblyReactiveSlot(row: Int, column: Int, player: Player?): Slot {
        if (!isInside(row, column)) {
            return emptyFillerSlot
        }

        return components.getSlotAt(row, column, player, this)
    }

    private fun isInside(row: Int, column: Int): Boolean = row in 1..this.rows && column in 1..this.columns

    override fun getSlot(row: Int, column: Int): Slot =
        getPossiblyReactiveSlot(row, column, null)

    override fun getSlot(row: Int, column: Int, player: Player): Slot =
        getPossiblyReactiveSlot(row, column, player)

    /**
     * Implementation notes:
     * - `rendered.render()`: Run second render with updated state from onOpen
     * - `rendered.refreshDynamicTitle()`: The inventory is now the player's open top inventory, so substitute
     *   any page placeholders in the title for the initial page.
     * - `player.removeForcedRenderedInventory()`: Stop forcing the menu to be open, as Player#openInventory#topInventory is now the menu
     */
    override fun open(player: Player): Inventory {
        val rendered = RenderedInventory(this, player)

        forceRenderedInventory(player, rendered)

        runOnRender(player)

        onOpen.forEach { it.handle(player, this) }

        val resolvedTitle = rendered.resolveDynamicTitle()

        @Suppress("DEPRECATION")
        val inventory = if (columns == 9) {
            Bukkit.createInventory(null, rows * columns, resolvedTitle ?: title)
        } else {
            Bukkit.createInventory(null, InventoryType.DISPENSER, resolvedTitle ?: title)
        }

        MenuHandler.registerInventory(rendered, inventory)
        resolvedTitle?.let { rendered.markTitleRendered(it) }

        rendered.renderDefaultCaptiveItems()

        rendered.render()

        player.openInventory(inventory)

        rendered.refreshDynamicTitle()

        player.removeForcedRenderedInventory()

        return inventory
    }

    /**
     * Run the close handlers and unregister the closed inventory.
     *
     * @param event The close event.
     */
    fun handleClose(event: InventoryCloseEvent) {
        onClose.forEach { it.handle(event, this) }
        MenuHandler.unregisterInventory(event.inventory)
    }

    override fun getRows() = rows

    override fun getColumns() = columns

    override fun getTitle() = title

    override fun getCaptiveItems(player: Player): List<ItemStack> {
        val inventory = player.renderedInventory ?: return emptyList()
        return inventory.captiveItems.values.toList()
    }

    override fun getCaptiveItem(player: Player, row: Int, column: Int): ItemStack? {
        if (!isInside(row, column)) {
            return null
        }

        val inventory = player.renderedInventory ?: return null
        return inventory.captiveItems[GUIPosition(row, column)]
    }

    override fun callEvent(player: Player, event: MenuEvent) {
        for (handler in menuEventHandlers) {
            if (handler.canHandleEvent(event)) {
                handler.handle(event, player)
            }
        }
    }

    private fun <T : MenuEvent> MenuEventHandler<T>.handle(event: MenuEvent, player: Player) {
        this.handle(player, this@EcoMenu, event as T)
    }

    override fun setState(player: Player, key: String, value: Any?) {
        val inventory = player.renderedInventory ?: return
        inventory.state[key] = value
    }

    override fun getState(player: Player): Map<String, Any?> {
        val inventory = player.renderedInventory ?: return emptyMap()
        return inventory.state.toMap()
    }

    override fun <T : Any> getState(player: Player, key: String): T? {
        val inventory = player.renderedInventory ?: return null
        return inventory.state[key] as? T?
    }

    override fun removeState(player: Player, key: String) {
        val inventory = player.renderedInventory ?: return
        inventory.state.remove(key)
    }

    override fun clearState(player: Player) {
        val inventory = player.renderedInventory ?: return
        inventory.state.clear()
    }

    override fun refresh(player: Player) {
        player.renderedInventory?.render()
    }

    override fun allowsChangingHeldItem(): Boolean = this.allowsChangingHeldItem

    /**
     * Run the render handlers for a player.
     *
     * @param player The player.
     */
    fun runOnRender(player: Player) {
        onRender.forEach { it(player, this) }
    }
}

/**
 * A component placed in a menu, with the offset of one menu position within it.
 *
 * @property component The component.
 * @property rowOffset The 1-based row within the component.
 * @property columnOffset The 1-based column within the component.
 */
data class OffsetComponent(
    val component: GUIComponent,
    val rowOffset: Int,
    val columnOffset: Int
)

/**
 * A 1-based row and column in a menu.
 *
 * @property row The row.
 * @property column The column.
 */
data class GUIPosition(
    val row: Int,
    val column: Int
)

/**
 * An empty filler slot, shown where no component provides a slot.
 */
val emptyFillerSlot = FillerSlot(ItemStack(Material.AIR))
