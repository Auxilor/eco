package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.helper.openMenu
import wiki.ecohub.game.item.isEcoEmpty
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.modules.menus.slot.captive.CaptiveItemChangeEvent
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private val emptyTestableItem = EmptyTestableItem()

private const val RENDERED_TITLE_KEY = "eco:rendered_title"

/** The menu each player is treated as having open before its inventory opens, by player UUID. */
internal val trackedForceRendered = ConcurrentHashMap<UUID, RenderedInventory>()

/**
 * Force a rendered menu to be treated as open for a player, before the inventory is actually opened.
 *
 * @param player The player.
 * @param menu The rendered menu.
 */
fun forceRenderedInventory(player: Player, menu: RenderedInventory) {
    trackedForceRendered[player.uniqueId] = menu
}

// Workaround because 1.21 has OpenInventory as an interface instead of an abstract class like in previous versions
/**
 * Gets a player's top inventory.
 */
interface TopInventoryProxy {
    /**
     * Get the player's open top inventory.
     *
     * @param player The player.
     * @return The top inventory.
     */
    fun getTopInventory(player: Player): Inventory
}

/**
 * One player's open instance of an [EcoMenu].
 *
 * @property menu The menu.
 * @property player The viewer.
 */
class RenderedInventory(
    val menu: EcoMenu,
    val player: Player
) {
    /**
     * The inventory this menu is shown in, set when it is registered.
     */
    lateinit var inventory: Inventory

    private val title by lazy { menu.getTitle().withPlaceholdersFor(player) }

    // Per-menu state on the viewer's thread, like the maps below.
    private val shownItems: MutableMap<GUIPosition, ItemStack> = Collections.synchronizedMap(mutableMapOf())

    private fun isPlacedByPlayer(slot: Slot, position: GUIPosition, item: ItemStack): Boolean = if (slot.isCaptiveFromEmpty()) {
        !item.isEcoEmpty
    } else {
        item != slot.getItemStack(player) && item != shownItems[position] && !emptyTestableItem.matches(item)
    }

    private fun show(slot: Slot, position: GUIPosition, index: Int) {
        val item = slot.getItemStack(player).withPlaceholdersFor(player)

        shownItems[position] = item
        inventory.setItem(index, item)
    }

    /**
     * Forgets the item last shown in a captive slot once it is gone, so an equal item placed later counts.
     *
     * A slot that is captive from empty is emptied first, so the item it showed is not taken for a placed one.
     */
    private fun forgetShown(slot: Slot, position: GUIPosition, index: Int) {
        val shown = shownItems[position] ?: return
        val isStillShown = inventory.getItem(index) == shown

        if (isStillShown && !slot.isCaptiveFromEmpty()) {
            return
        }

        shownItems.remove(position)

        if (isStillShown) {
            inventory.setItem(index, null)
        }
    }

    // Per-menu state on the viewer's thread; state holds null values, which ConcurrentHashMap rejects.
    /**
     * Captive items by position, as of the last render.
     */
    val captiveItems: MutableMap<GUIPosition, ItemStack> = Collections.synchronizedMap(mutableMapOf())
    // Per-menu state on the viewer's thread; state holds null values, which ConcurrentHashMap rejects.
    /**
     * The menu state for this viewer.
     */
    val state: MutableMap<String, Any?> = Collections.synchronizedMap(mutableMapOf())

    /**
     * Render the menu into the inventory.
     *
     * Captive slots keep the item the player put there; other slots get their current item, with the viewer's placeholders in its name and lore replaced. Fires a [CaptiveItemChangeEvent] for each captive slot that changed, then runs the render handlers and updates the title. Does nothing, and unregisters the inventory, if this menu is no longer open.
     */
    fun render() {
        if (!::inventory.isInitialized) {
            return
        }

        if (this.menu != player.openMenu) {
            MenuHandler.unregisterInventory(this.inventory)
            return
        }

        val rows = menu.getRows()
        val columns = menu.getColumns()
        val totalSlots = rows * columns
        val newCaptive = mutableMapOf<GUIPosition, ItemStack>()

        val captiveFlags = BooleanArray(totalSlots)

        for (index in 0 until totalSlots) {
            val position = GUIPosition(row = index / columns + 1, column = index % columns + 1)
            val slot = menu.getSlot(row = position.row, column = position.column, player)

            if (slot.isCaptive(player, menu)) {
                captiveFlags[index] = true
                forgetShown(slot, position, index)
                inventory.getItem(index)?.takeIf { isPlacedByPlayer(slot, position, it) }?.let { newCaptive[position] = it }
            } else {
                show(slot, position, index)
            }
        }

        val hasCaptiveChanged = updateCaptive(newCaptive)

        menu.runOnRender(player)

        refreshDynamicTitle()

        if (hasCaptiveChanged) {
            for (index in captiveFlags.indices.filterNot { captiveFlags[it] }) {
                val position = GUIPosition(row = index / columns + 1, column = index % columns + 1)

                show(menu.getSlot(row = position.row, column = position.column, player), position, index)
            }
        }
    }

    private fun updateCaptive(newCaptive: Map<GUIPosition, ItemStack>): Boolean {
        val previousCaptive = captiveItems.toMap()
        captiveItems.clear()
        captiveItems.putAll(newCaptive)

        val changed = (previousCaptive.keys union newCaptive.keys).filter { previousCaptive[it] != newCaptive[it] }

        for (position in changed) {
            menu.callEvent(
                player,
                CaptiveItemChangeEvent(
                    row = position.row,
                    column = position.column,
                    before = previousCaptive[position],
                    after = newCaptive[position]
                )
            )
        }

        return changed.isNotEmpty()
    }

    /**
     * Get the title with `%page%`, `%max_page%` and the viewer's placeholders replaced. The viewer's placeholders keep the value they had when the menu opened.
     *
     * @return The resolved title, or null if the title is the same for every viewer and page.
     */
    fun resolveDynamicTitle(): String? {
        if (!title.contains("%page%") && !title.contains("%max_page%")) {
            return title.takeIf { it != menu.getTitle() }
        }

        return title
            .replace(oldValue = "%page%", newValue = menu.getPage(player).toString())
            .replace(oldValue = "%max_page%", newValue = menu.getMaxPage(player).toString())
    }

    /**
     * Record the title last shown, so it is not set again unchanged.
     *
     * @param title The title.
     */
    fun markTitleRendered(title: String) {
        state[RENDERED_TITLE_KEY] = title
    }

    /**
     * Implementation notes:
     * - `if (player.openInventory.topInventory !== inventory)`: Skip the first render inside open(), before this inventory becomes the
     *   player's open top inventory. setTitle would target the wrong view.
     */
    fun refreshDynamicTitle() {
        val resolved = resolveDynamicTitle() ?: return

        if (state[RENDERED_TITLE_KEY] == resolved) {
            return
        }

        if (player.openInventory.topInventory !== inventory) {
            return
        }

        @Suppress("DEPRECATION")
        player.openInventory.title = resolved
        markTitleRendered(resolved)
    }

    /**
     * Put each captive slot's default item into the inventory.
     */
    fun renderDefaultCaptiveItems() {
        var bukkit = 0
        for (row in 1..menu.getRows()) {
            for (column in 1..menu.getColumns()) {
                val slot = menu.getSlot(row, column, player)

                if (slot.isCaptive(player, menu)) {
                    inventory.setItem(bukkit, slot.getItemStack(player))
                }

                bukkit++
            }
        }
    }
}
