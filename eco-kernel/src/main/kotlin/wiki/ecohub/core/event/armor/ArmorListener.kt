package wiki.ecohub.core.event.armor

import org.bukkit.Bukkit
import org.bukkit.entity.HumanEntity
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemBreakEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.inventory.ItemStack

private val ARMOR_CLICK_SLOTS = setOf(
    InventoryType.SlotType.ARMOR,
    InventoryType.SlotType.QUICKBAR,
    InventoryType.SlotType.CONTAINER
)

/**
 * Fires [ArmorEquipEvent] when a player's armor might have changed, on Spigot and Paper.
 */
class ArmorListener : Listener {
    /**
     * Implementation notes:
     * - `return`: Used for drag and drop checking to make sure you aren't trying to place a helmet in the boots slot.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun inventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return

        if (event.action == InventoryAction.NOTHING || !isPlayerInventoryClick(event)) {
            return
        }

        val isEquipping = if (event.click == ClickType.SHIFT_LEFT || event.click == ClickType.SHIFT_RIGHT) {
            isShiftEquip(event, player)
        } else {
            isDirectEquip(event)
        }

        if (isEquipping) {
            Bukkit.getPluginManager().callEvent(ArmorEquipEvent(player))
        }
    }

    private fun isPlayerInventoryClick(event: InventoryClickEvent): Boolean {
        val clickedInventory = event.clickedInventory

        return event.slotType in ARMOR_CLICK_SLOTS &&
            (clickedInventory == null || clickedInventory.type == InventoryType.PLAYER) &&
            (event.inventory.type == InventoryType.CRAFTING || event.inventory.type == InventoryType.PLAYER)
    }

    private fun isShiftEquip(event: InventoryClickEvent, player: Player): Boolean {
        val armorType = ArmorType.matchType(event.currentItem) ?: return false
        val isTakingOff = event.rawSlot == armorType.slot

        return isTakingOff != isAirOrNull(armorType.wornBy(player))
    }

    private fun isDirectEquip(event: InventoryClickEvent): Boolean {
        val cursorType = ArmorType.matchType(event.cursor)

        if (cursorType != null && event.rawSlot != cursorType.slot) {
            return false
        }

        val movedItem = when {
            event.click == ClickType.NUMBER_KEY -> movedByNumberKey(event)
            isAirOrNull(event.cursor) && !isAirOrNull(event.currentItem) -> event.currentItem
            else -> event.cursor
        }

        return ArmorType.matchType(movedItem)?.slot == event.rawSlot
    }

    private fun movedByNumberKey(event: InventoryClickEvent): ItemStack? {
        val clickedInventory = event.clickedInventory ?: return event.cursor

        return clickedInventory.getItem(event.hotbarButton)?.takeUnless { isAirOrNull(it) }
            ?: event.currentItem?.takeUnless { isAirOrNull(it) }
            ?: event.cursor
    }

    /**
     * Implementation notes:
     * - `val newArmorType = ArmorType.matchType(e.item)`: Right-clicking armor equips it into an empty slot, and swaps it with the piece
     *   already worn if the slot is occupied, so the armor doesn't have to be air.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    fun playerInteractEvent(e: PlayerInteractEvent) {
        if (e.useItemInHand() == Event.Result.DENY) {
            return
        }
        if (e.action == Action.PHYSICAL) {
            return
        }
        if (e.action == Action.RIGHT_CLICK_AIR || e.action == Action.RIGHT_CLICK_BLOCK) {
            val newArmorType = ArmorType.matchType(e.item)
            if (newArmorType != null) {
                val armorEquipEvent = ArmorEquipEvent(e.player)
                Bukkit.getPluginManager().callEvent(armorEquipEvent)
            }
        }
    }

    /**
     * Fire an equip event when armor is dragged into its slot.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun inventoryDrag(event: InventoryDragEvent) {
        val type = ArmorType.matchType(event.oldCursor)
        if (event.rawSlots.isEmpty()) {
            return
        }
        if (type != null && type.slot == event.rawSlots.stream().findFirst().orElse(0)) {
            val armorEquipEvent = ArmorEquipEvent(
                event.whoClicked as Player
            )
            Bukkit.getPluginManager().callEvent(armorEquipEvent)
        }
    }

    /**
     * Fire an equip event when a player joins.
     *
     * @param event The event.
     */
    @EventHandler
    fun playerJoinEvent(event: PlayerJoinEvent) {
        val armorEquipEvent = ArmorEquipEvent(event.player)
        Bukkit.getPluginManager().callEvent(armorEquipEvent)
    }

    /**
     * Fire an equip event when a player respawns.
     *
     * @param event The event.
     */
    @EventHandler
    fun playerRespawnEvent(event: PlayerRespawnEvent) {
        val armorEquipEvent = ArmorEquipEvent(event.player)
        Bukkit.getPluginManager().callEvent(armorEquipEvent)
    }

    /**
     * Fire an equip event when a piece of armor breaks.
     *
     * @param event The event.
     */
    @EventHandler
    fun itemBreakEvent(event: PlayerItemBreakEvent) {
        val type = ArmorType.matchType(event.brokenItem)
        if (type != null) {
            val p = event.player
            val armorEquipEvent = ArmorEquipEvent(p)
            Bukkit.getPluginManager().callEvent(armorEquipEvent)
        }
    }

    /**
     * Fire an equip event when a player dies with armor and does not keep their inventory.
     *
     * @param event The event.
     */
    @EventHandler
    fun playerDeathEvent(event: PlayerDeathEvent) {
        val p = event.entity
        if (event.keepInventory) {
            return
        }
        for (i in p.inventory.armorContents) {
            if (!isAirOrNull(i)) {
                Bukkit.getPluginManager().callEvent(ArmorEquipEvent(p))
            }
        }
    }

    /**
     * Static members of [ArmorListener].
     */
    companion object {
        /**
         * Get if an item is null or air.
         *
         * @param item The item.
         * @return If the item is null or air.
         */
        fun isAirOrNull(item: ItemStack?): Boolean = item == null || item.type.isAir
    }
}

private fun ArmorType.wornBy(player: HumanEntity): ItemStack? = when (this) {
    ArmorType.HELMET -> player.inventory.helmet
    ArmorType.CHESTPLATE -> player.inventory.chestplate
    ArmorType.LEGGINGS -> player.inventory.leggings
    ArmorType.BOOTS -> player.inventory.boots
}
