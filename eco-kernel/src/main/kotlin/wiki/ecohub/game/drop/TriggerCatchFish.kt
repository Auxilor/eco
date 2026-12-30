package wiki.ecohub.game.drop

import org.bukkit.entity.Item
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerFishEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.DropCause
import wiki.ecohub.rules.trigger.DropContext
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.concurrent.ConcurrentHashMap

/**
 * The `catch_fish` trigger: fires when a player catches a fish, letting drop effects edit the catch.
 */
object TriggerCatchFish : Trigger("catch_fish") {
    override val description = "Fires when the player successfully catches a fish."

    override val categories = setOf("fishing")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the catch.",
        TriggerParameter.ITEM to "The item that was caught.",
        TriggerParameter.VALUE to "The amount of XP dropped."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    private val pendingExtras = ConcurrentHashMap<PlayerFishEvent, List<ItemStack>>()

    /**
     * Run the drop pipeline over a catch. The first drop replaces the caught item; the rest are dropped once the event resolves.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerFishEvent) {
        if (event.state != PlayerFishEvent.State.CAUGHT_FISH) return

        val player = event.player
        val caught = event.caught as? Item ?: return

        val caughtStack = caught.itemStack

        val context = DropContext(
            player = player,
            tool = player.inventory.itemInMainHand
        )

        val contributed = LibreforgeDrops.contributions(DropCause.FISHING, context, event.hook.location)
        val initialDrops = listOf(caughtStack) + contributed.items

        val editableEvent = EditableDropEvent(
            initialDrops = initialDrops,
            cause = DropCause.FISHING,
            context = context,
            dropLocation = event.hook.location,
            cancellable = event
        )

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = editableEvent.dropLocation,
                event = editableEvent,
                item = caughtStack,
                value = event.expToDrop.toDouble()
            )
        )

        val dropResults = editableEvent.items

        if (editableEvent.drops.isEmpty()) {
            caught.remove()
        } else {
            caught.itemStack = editableEvent.drops.first()

            val extras = editableEvent.drops.drop(1)
            if (extras.isNotEmpty()) {
                pendingExtras[event] = extras
            }
        }

        event.expToDrop += dropResults.sumOf { it.xp } + contributed.xp
    }

    /**
     * Drop the extra items from a catch, unless the event was cancelled.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun dropExtras(event: PlayerFishEvent) {
        val extras = pendingExtras.remove(event) ?: return
        val caught = event.caught as? Item
        if (event.isCancelled || caught == null) return

        for (extra in extras) {
            caught.world.dropItemNaturally(caught.location, extra)
        }
    }
}
