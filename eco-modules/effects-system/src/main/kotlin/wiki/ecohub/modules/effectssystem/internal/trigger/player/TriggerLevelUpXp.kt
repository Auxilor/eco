package wiki.ecohub.modules.effectssystem.internal.trigger.player

import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerLevelChangeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `level_up_xp`, which fires when the player gains an XP level.
 */
object TriggerLevelUpXp : Trigger("level_up_xp") {
    override val description = "Fires when the player gains an XP level."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The player's new XP level."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VALUE
    )

    /**
     * Dispatches this trigger from [PlayerLevelChangeEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerLevelChangeEvent) {
        val player = event.player

        if (event.newLevel < event.oldLevel) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                value = event.newLevel.toDouble()
            )
        )
    }
}
