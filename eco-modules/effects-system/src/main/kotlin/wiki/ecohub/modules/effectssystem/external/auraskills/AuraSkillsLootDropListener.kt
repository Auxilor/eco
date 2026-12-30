package wiki.ecohub.modules.effectssystem.external.auraskills

import dev.aurelium.auraskills.api.event.loot.LootDropEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.drop.TelekinesisUtils
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.drop.TriggerBlockItemDrop
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData

private val MINING_CAUSES = setOf(
    LootDropEvent.Cause.MINING_LUCK,
    LootDropEvent.Cause.MINING_OTHER_LOOT
)

/**
 * Routes AuraSkills mining loot drops through the block item drop trigger.
 */
object AuraSkillsLootDropListener : Listener {
    /**
     * Handles a mining [LootDropEvent] with no entity source.
     *
     * Dispatches the block item drop trigger with an editable copy of the drop. Cancels the event if every drop was
     * removed, sends the drops and XP to the player if telekinesis applies, and otherwise replaces the dropped item.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun handle(event: LootDropEvent) {
        if (event.cause !in MINING_CAUSES) return
        if (event.entity != null) return

        val originalItem = event.item
        if (originalItem.type.isAir || originalItem.amount <= 0) return

        val editableEvent = EditableDropEvent(
            initialDrops = listOf(originalItem),
            cause = DropCause.BLOCK,
            context = DropContext(
                player = event.player,
                block = null,
                tool = event.player.inventory.itemInMainHand
            ),
            dropLocation = event.location,
            cancellable = event
        )

        TriggerBlockItemDrop.dispatch(
            event.player.toDispatcher(),
            TriggerData(
                player = event.player,
                block = null,
                location = event.location,
                event = editableEvent,
                item = null,
                value = originalItem.amount.toDouble()
            )
        )

        val dropResults = editableEvent.items

        if (editableEvent.drops.isEmpty()) {
            event.isCancelled = true
            return
        }

        val totalXP = dropResults.sumOf { it.xp }

        if (TelekinesisUtils.testPlayer(event.player)) {
            event.isCancelled = true
            DropQueue(event.player)
                .setLocation(event.location)
                .addItems(dropResults.map { it.item })
                .addXP(totalXP)
                .forceTelekinesis()
                .push()
            return
        }

        event.item = editableEvent.drops.first()

        if (totalXP > 0) {
            DropQueue(event.player)
                .setLocation(event.location)
                .addXP(totalXP)
                .push()
        }
    }
}
