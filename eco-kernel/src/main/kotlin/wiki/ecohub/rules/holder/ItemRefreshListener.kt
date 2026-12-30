package wiki.ecohub.rules.holder

import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityPickupItemEvent
import org.bukkit.event.entity.EntityShootBowEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCreativeEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerBucketEmptyEvent
import org.bukkit.event.player.PlayerBucketFillEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerItemBreakEvent
import org.bukkit.event.player.PlayerItemConsumeEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.event.armor.ArmorChangeEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.isEmptyStack
import wiki.ecohub.rules.holder.slot.ItemScope
import wiki.ecohub.rules.holder.slot.NumericSlotType
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.rules.holder.slot.SlotTypeBoots
import wiki.ecohub.rules.holder.slot.SlotTypeChestplate
import wiki.ecohub.rules.holder.slot.SlotTypeHelmet
import wiki.ecohub.rules.holder.slot.SlotTypeLeggings
import wiki.ecohub.rules.holder.slot.SlotTypeMainhand
import wiki.ecohub.rules.holder.slot.SlotTypeOffhand

/**
 * Signals [HolderChange.Items] on item changes. Every change is applied in the next tick, after the
 * event has completed, so listener priority does not affect correctness.
 */
@Suppress("unused", "UNUSED_PARAMETER")
object ItemRefreshListener : Listener {
    private fun Entity.signalItems(scope: SignalScope? = null) =
        HolderStates.signal(this.toDispatcher(), HolderChange.Items, scope)

    private val armorSlots = listOf(SlotTypeHelmet, SlotTypeChestplate, SlotTypeLeggings, SlotTypeBoots) +
            (36..39).map { NumericSlotType(it) }

    // Using up a plain item can't change holders when refresh.held.require-meta is on.
    private fun isPlain(item: ItemStack?): Boolean =
        plugin.configYml.getBool("refresh.held.require-meta") && (item == null || item.isEmptyStack)

    /**
     * Signal an item change scoped to the picked up item's type.
     *
     * Skipped unless `refresh.pickup.enabled`; with `refresh.pickup.require-meta`, items with no meta
     * are ignored.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onItemPickup(event: EntityPickupItemEvent) {
        if (!plugin.configYml.getBool("refresh.pickup.enabled")) {
            return
        }

        if (plugin.configYml.getBool("refresh.pickup.require-meta") && !event.item.itemStack.hasItemMeta()) {
            return
        }

        event.entity.signalItems(ItemScope.ofTypes(listOf(event.item.itemStack.type)))
    }

    /**
     * Signal a respawn for the player.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onRespawn(event: PlayerRespawnEvent) {
        HolderStates.signal(event.player.toDispatcher(), HolderChange.Respawn)
    }

    /**
     * Signal an item change scoped to the dropped item's type.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onInventoryDrop(event: PlayerDropItemEvent) {
        event.player.signalItems(ItemScope.ofTypes(listOf(event.itemDrop.itemStack.type)))
    }

    /**
     * Signal an item change scoped to the main hand and the old and new hotbar slots.
     *
     * With `refresh.held.require-meta`, skipped if neither item has meta.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onChangeSlot(event: PlayerItemHeldEvent) {
        val player = event.player

        if (plugin.configYml.getBool("refresh.held.require-meta")) {
            val oldItem = player.inventory.getItem(event.previousSlot)
            val newItem = player.inventory.getItem(event.newSlot)
            if (oldItem?.hasItemMeta() != true && newItem?.hasItemMeta() != true) {
                return
            }
        }

        player.signalItems(
            ItemScope.ofSlots(SlotTypeMainhand, NumericSlotType(event.previousSlot), NumericSlotType(event.newSlot))
        )
    }

    /**
     * Signal an item change scoped to the armor slots.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onArmorChange(event: ArmorChangeEvent) {
        event.player.signalItems(ItemScope.from(armorSlots, emptyList()))
    }

    /**
     * Signal an item change scoped to the main hand, offhand and held slot.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onSwapHands(event: PlayerSwapHandItemsEvent) {
        val player = event.player

        player.signalItems(
            ItemScope.ofSlots(SlotTypeMainhand, SlotTypeOffhand, NumericSlotType(player.inventory.heldItemSlot))
        )
    }

    // Cancelled clicks and drags count too: GUI plugins cancel them and move the items themselves.
    /**
     * Implementation notes:
     * - `HolderStates.signalInventoryClick(player.toDispatcher(), clickScope(ev...`: Rate limited by refresh.inventory-click.timeout; a click inside the window is delayed, not dropped.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return

        HolderStates.signalInventoryClick(player.toDispatcher(), clickScope(event, player))
    }

    /**
     * Signal an inventory click for a drag, including cancelled ones.
     *
     * In the player's own inventory it is scoped to the hands and the dragged item's type; in any
     * other inventory everything is re-checked.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun onInventoryDrag(event: InventoryDragEvent) {
        val player = event.whoClicked as? Player ?: return

        val scope = if (isOwnInventory(event.view)) {
            ItemScope.from(listOf(SlotTypeMainhand, SlotTypeOffhand), listOf(event.oldCursor.type))
        } else {
            null
        }

        HolderStates.signalInventoryClick(player.toDispatcher(), scope)
    }

    // In another inventory, a GUI plugin may change any item itself, so everything is re-checked.
    private fun isOwnInventory(view: InventoryView): Boolean =
        view.topInventory.type == InventoryType.CRAFTING

    private fun clickScope(event: InventoryClickEvent, player: Player): SignalScope? {
        if (event is InventoryCreativeEvent || !isOwnInventory(event.view)) {
            return null
        }

        val slots = mutableListOf<SlotType>(SlotTypeMainhand, SlotTypeOffhand)
        val types = mutableListOf(event.cursor.type)

        event.currentItem?.let { types += it.type }

        if (event.clickedInventory?.type == InventoryType.PLAYER) {
            slots += NumericSlotType(event.slot)
        }

        if (event.hotbarButton >= 0) {
            slots += NumericSlotType(event.hotbarButton)
            player.inventory.getItem(event.hotbarButton)?.let { types += it.type }
        }

        return ItemScope.from(slots, types)
    }

    /**
     * Signal an item change when a player's item breaks.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onItemBreak(event: PlayerItemBreakEvent) {
        event.player.signalItems()
    }

    /**
     * Signal an item change when a player consumes an item.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onItemConsume(event: PlayerItemConsumeEvent) {
        event.player.signalItems()
    }

    /**
     * Signal an item change when a player places a block, unless the item is plain and
     * `refresh.held.require-meta` is on.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBlockPlace(event: BlockPlaceEvent) {
        if (isPlain(event.itemInHand)) {
            return
        }

        event.player.signalItems()
    }

    /**
     * Signal an item change when a player empties a bucket.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBucketEmpty(event: PlayerBucketEmptyEvent) {
        event.player.signalItems()
    }

    /**
     * Signal an item change when a player fills a bucket.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBucketFill(event: PlayerBucketFillEvent) {
        event.player.signalItems()
    }

    /**
     * Implementation notes:
     * - `val player = event.entity as? Player ?: return`: Mobs' equipment changes are signalled by the equipment listener, or picked up by polling.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onShootBow(event: EntityShootBowEvent) {
        val player = event.entity as? Player ?: return

        if (isPlain(event.consumable)) {
            return
        }

        player.signalItems()
    }

    /**
     * Signal an item change when a player dies.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onDeath(event: PlayerDeathEvent) {
        event.entity.signalItems()
    }
}
