package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.block.data.type.NoteBlock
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
 * Trigger `note_block_play`, which fires when the player plays a note block.
 */
object TriggerNoteBlockPlay : Trigger("note_block_play") {
    override val description = "Fires when the player plays a note block."

    override val categories = setOf("interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The note block.",
        TriggerParameter.LOCATION to "The location of the note block.",
        TriggerParameter.TEXT to "The instrument of the note block."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerInteractEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        if (event.action != Action.RIGHT_CLICK_BLOCK) return
        val block = event.clickedBlock ?: return
        if (block.type != materialOf("minecraft:note_block")) return

        val instrument = (block.blockData as? NoteBlock)?.run { instrument.name } ?: return
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                block = block,
                location = block.location,
                text = instrument
            )
        )
    }
}
