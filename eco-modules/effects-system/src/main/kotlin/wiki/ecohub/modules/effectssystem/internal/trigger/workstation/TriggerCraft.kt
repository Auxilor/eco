package wiki.ecohub.modules.effectssystem.internal.trigger.workstation

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `craft`, which fires when the player crafts an item.
 */
object TriggerCraft : Trigger("craft") {
    override val description = "Fires when the player crafts an item."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.ITEM to "The crafted item.",
        TriggerParameter.VALUE to "The number of items crafted."
    )

    private const val CRAFTING_FAILED = 0

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [CraftItemEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun handle(event: CraftItemEvent) {
        if (event.result == Event.Result.DENY) {
            return
        }

        if (event.action == InventoryAction.NOTHING || event.inventory.result == null) {
            return
        }

        val player = event.whoClicked as? Player ?: return

        val item = event.recipe.result

        val amountPerCraft = (event.inventory.result?.amount ?: 0).takeIf { it > 0 }
            ?: item.amount.coerceAtLeast(1)

        val cursor = event.cursor

        val recipeRepetitions = when {
            event.click == ClickType.NUMBER_KEY -> handleNumberKeyCompletion(cursor, player, event)
            event.click == ClickType.DROP || event.click == ClickType.CONTROL_DROP -> handleDropCompletion(cursor)
            event.click == ClickType.SWAP_OFFHAND -> handleSwapOffhandCompletion(player)
            event.click.isShiftClick -> handleShiftClickCompletion(event, item, amountPerCraft)
            else -> 1
        }

        if (recipeRepetitions == CRAFTING_FAILED) {
            return
        }

        val totalItemsCrafted = amountPerCraft * recipeRepetitions

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = item,
                value = totalItemsCrafted.toDouble()
            )
        )
    }

    private fun handleShiftClickCompletion(event: CraftItemEvent, result: ItemStack, amountPerCraft: Int): Int {
        val inventoryContent = event.view.topInventory.storageContents
            .filterNot { item -> item == null || item.type.isAir }
            .drop(1)

        val playerInventory = event.view.bottomInventory as PlayerInventory

        val contents = playerInventory.storageContents.toList()

        val totalPossibleSlotsForItems = contents.sumOf { item ->
            when {
                item == null || item.type.isAir -> result.maxStackSize
                item.isSimilar(result) -> result.maxStackSize - item.amount
                else -> 0
            }
        }

        if (totalPossibleSlotsForItems == 0) {
            return CRAFTING_FAILED
        }

        if (inventoryContent.isEmpty()) {
            return 0
        }

        return inventoryContent.minOf { checkNotNull(it).amount }.coerceAtMost(totalPossibleSlotsForItems / amountPerCraft)
    }

    // Implementation notes:
    // - `return if (playerOffhandIsNotEmpty)`: Can't craft into off-hand if off-hand is full.
    private fun handleSwapOffhandCompletion(player: Player): Int {
        val playerOffhandIsNotEmpty = !player.inventory.getItem(EquipmentSlot.OFF_HAND).type.isAir
        return if (playerOffhandIsNotEmpty) {
            CRAFTING_FAILED
        } else {
            1
        }
    }

    // Implementation notes:
    // - `val curseIsNotEmpty = cursor != null && !cursor.type.isAir`: Drop crafting with Q fails if cursor is full
    private fun handleDropCompletion(cursor: ItemStack?): Int {
        val curseIsNotEmpty = cursor != null && !cursor.type.isAir
        return if (curseIsNotEmpty) {
            CRAFTING_FAILED
        } else {
            1
        }
    }

    // Implementation notes:
    // - `return if (cursorIsNotEmpty || playerHasItemInSlot)`: Hotbar crafting fails if cursor contains item, or hotbar destination is not empty.
    private fun handleNumberKeyCompletion(cursor: ItemStack?, player: Player, event: CraftItemEvent): Int {
        val cursorIsNotEmpty = cursor != null && !cursor.type.isAir
        val playerHasItemInSlot = player.inventory.getItem(event.hotbarButton) != null
        return if (cursorIsNotEmpty || playerHasItemInSlot) {
            CRAFTING_FAILED
        } else {
            1
        }
    }
}
