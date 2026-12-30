package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.event.EventHandler
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `click_block`, which fires when the player clicks on a block.
 */
object TriggerClickBlock : Trigger("click_block") {
    override val description = "Fires when the player clicks on a block."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf(
        "Fishing rods, bows, crossbows, and tridents fire on both left and right click; all other items fire on right click only."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The block that was clicked.",
        TriggerParameter.LOCATION to "The location of the clicked block."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    private val LEFT_CLICK_ITEMS = listOf(
        materialOf("minecraft:fishing_rod"),
        materialOf("minecraft:bow"),
        materialOf("minecraft:crossbow"),
        materialOf("minecraft:trident")
    )

    /**
     * Dispatches this trigger from [PlayerInteractEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerInteractEvent) {
        val block = event.clickedBlock ?: return
        val player = event.player

        if (event.hand != EquipmentSlot.HAND) {
            return
        }

        val itemType = event.item?.type

        if (itemType != null && LEFT_CLICK_ITEMS.contains(itemType)) {
            if (event.action != Action.LEFT_CLICK_BLOCK && event.action != Action.RIGHT_CLICK_BLOCK) {
                return
            }
        } else {
            if (event.action != Action.RIGHT_CLICK_BLOCK) {
                return
            }
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = block.location,
                block = block,
                event = event
            )
        )
    }
}
