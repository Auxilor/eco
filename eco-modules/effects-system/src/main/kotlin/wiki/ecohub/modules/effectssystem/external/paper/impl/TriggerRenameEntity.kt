package wiki.ecohub.modules.effectssystem.external.paper.impl

import io.papermc.paper.event.player.PlayerNameEntityEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.toLegacy

/**
 * Trigger `rename_entity`.
 *
 * Fires when the player renames an entity with a name tag.
 */
object TriggerRenameEntity : Trigger("rename_entity") {
    override val description = "Fires when the player renames an entity with a name tag."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires Paper to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity that was renamed.",
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The new name applied to the entity."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerNameEntityEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerNameEntityEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                victim = event.entity,
                text = event.name?.toLegacy(),
                event = event
            )
        )
    }
}
