package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.events.CMIPlayerNickNameChangeEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player's nickname is changed.
 *
 * Registered as the `cmi_nickname_change` trigger.
 */
object TriggerCmiNicknameChange : Trigger("cmi_nickname_change") {
    override val description = "Fires when the player's nickname is changed."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The new nickname."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Handles `CMIPlayerNickNameChangeEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: CMIPlayerNickNameChangeEvent) {
        val player = event.user?.player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                text = event.nickName
            )
        )
    }
}
