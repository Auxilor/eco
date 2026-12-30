package wiki.ecohub.modules.effectssystem.external.pyrofishingpro.impl

import me.arsmagica.API.PyroFishCatchEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `pyro_catch_fish`.
 *
 * Fires when the player catches a fish through PyroFishingPro.
 */
object TriggerCatchFish : Trigger("pyro_catch_fish") {
    override val description = "Fires when the player catches a fish through PyroFishingPro."

    override val categories = setOf("fishing")

    override val additionalInfo = listOf("Requires PyroFishingPro to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The tier of the caught fish.",
        TriggerParameter.VALUE to "The fish number identifier."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT,
        TriggerParameter.VALUE
    )

    private val playerGetter = PyroFishCatchEvent::class.java.methods
        .firstOrNull { it.name == "getPlayer" && it.parameterCount == 0 }
        ?: PyroFishCatchEvent::class.java.getMethod("a")

    /**
     * Dispatches this trigger from [PyroFishCatchEvent].
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PyroFishCatchEvent) {
        val player = playerGetter.invoke(event) as? Player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = player.location,
                text = event.tier,
                value = event.fishNumber.toDouble()
            )
        )
    }
}
