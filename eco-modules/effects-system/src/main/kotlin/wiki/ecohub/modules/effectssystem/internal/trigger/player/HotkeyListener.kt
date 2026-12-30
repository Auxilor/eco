package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.event.PlayerOpenAdvancementsEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Hotkey
import wiki.ecohub.rules.trigger.TriggerData
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Listens for every key behind [TriggerHotkey], doing nothing for a key unless its trigger's
 * option is enabled.
 *
 * While a trigger is enabled, the key's normal action is always cancelled once it has fired,
 * and the advancements screen is closed.
 */
object HotkeyListener : Listener {
    private val inventoryDropActions = setOf(
        InventoryAction.DROP_ALL_CURSOR,
        InventoryAction.DROP_ONE_CURSOR,
        InventoryAction.DROP_ALL_SLOT,
        InventoryAction.DROP_ONE_SLOT
    )

    private val inventoryDrops = ConcurrentHashMap.newKeySet<UUID>()

    /**
     * Fires the `swap_hands` hotkey trigger and cancels the swap, if that trigger is enabled.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerSwapHandItemsEvent) {
        val player = event.player
        val trigger = TriggerHotkey.from(Hotkey.SWAP_HANDS, player.isSneaking)

        if (!trigger.option.isEnabled) {
            return
        }

        trigger.fire(player, event, player.inventory.itemInMainHand)
        event.isCancelled = true
    }

    /**
     * Fires the hotbar slot hotkey trigger and cancels the slot change, if that trigger is enabled.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerItemHeldEvent) {
        val hotkey = Hotkey.slot(event.newSlot) ?: return
        val player = event.player
        val trigger = TriggerHotkey.from(hotkey, player.isSneaking)

        if (!trigger.option.isEnabled) {
            return
        }

        trigger.fire(player, event, player.inventory.getItem(event.newSlot))
        event.isCancelled = true
    }

    /**
     * Marks a drop made by clicking in an inventory, so the drop that follows does not fire the
     * `drop` hotkey trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: InventoryClickEvent) {
        if (!TriggerHotkey.isAnyEnabled(Hotkey.DROP)) {
            return
        }

        if (event.action !in inventoryDropActions) {
            return
        }

        val player = event.whoClicked as? Player ?: return

        inventoryDrops += player.uniqueId
        plugin.scheduler.onEntity(player).run {
            inventoryDrops -= player.uniqueId
        }
    }

    /**
     * Fires the `drop` hotkey trigger and cancels the drop, if that trigger is enabled and the
     * drop was not made from an inventory.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerDropItemEvent) {
        val player = event.player
        val trigger = TriggerHotkey.from(Hotkey.DROP, player.isSneaking)

        if (!trigger.option.isEnabled) {
            return
        }

        if (inventoryDrops.remove(player.uniqueId)) {
            return
        }

        trigger.fire(player, event, event.itemDrop.itemStack)
        event.isCancelled = true
    }

    /**
     * Fires the `advancements` hotkey trigger and closes the screen, if that trigger is enabled.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PlayerOpenAdvancementsEvent) {
        val player = event.player
        val trigger = TriggerHotkey.from(Hotkey.ADVANCEMENTS, player.isSneaking)

        if (!trigger.option.isEnabled) {
            return
        }

        plugin.scheduler.onEntity(player).run {
            trigger.fire(player, null, player.inventory.getItem(EquipmentSlot.HAND))
            player.closeInventory()
        }
    }

    private fun TriggerHotkey.fire(player: Player, event: Event?, item: ItemStack?) {
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                item = item
            )
        )
    }
}
