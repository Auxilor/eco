package wiki.ecohub.modules.effectssystem.external.axplugins.axenvoy.impl

import com.artillexstudios.axenvoy.event.EnvoyCrateCollectEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `collect_envoy`.
 *
 * Fires when the player collects an AxEnvoy crate.
 */
object TriggerCollectEnvoy : Trigger("collect_envoy") {
    override val description = "Fires when the player collects an AxEnvoy crate."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf("Requires AxEnvoy to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The finish location of the collected crate.",
        TriggerParameter.TEXT to "The name of the envoy crate type that was collected."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [EnvoyCrateCollectEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EnvoyCrateCollectEvent) {
        val player = event.player ?: return
        val crate = event.crate ?: return
        val location = crate.finishLocation ?: return
        val crateType = crate.handle?.name ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = location,
                event = event,
                text = crateType
            )
        )
    }
}
