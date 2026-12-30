package wiki.ecohub.modules.effectssystem.external.spigot.impl

import org.bukkit.entity.AbstractVillager
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.MerchantInventory
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.isEmptyStack
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `villager_trade`.
 *
 * Fires when the player completes a trade with a villager.
 */
object TriggerVillagerTradeSpigot : Trigger("villager_trade") {
    override val description = "Fires when the player completes a trade with a villager."

    override val categories = setOf("economy")

    override val additionalInfo = listOf("On Spigot, taking several trades at once with shift-click fires once.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The villager that was traded with.",
        TriggerParameter.ITEM to "The item received from the trade.",
        TriggerParameter.VALUE to "The villager experience gained from the trade."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [InventoryClickEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: InventoryClickEvent) {
        val inventory = event.clickedInventory as? MerchantInventory ?: return
        if (event.slotType != InventoryType.SlotType.RESULT) {
            return
        }

        val player = event.whoClicked as? Player ?: return
        val result = event.currentItem?.takeUnless { it.isEmptyStack } ?: return
        val recipe = inventory.selectedRecipe ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = inventory.holder as? AbstractVillager,
                item = result,
                value = recipe.villagerExperience.toDouble()
            )
        )
    }
}
