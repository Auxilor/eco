package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import me.fergs.phantomdungeons.events.PlayerCurrencyGainEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.dispatchFor
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `pd_gain_currency`.
 *
 * Fires when the player gains a PhantomDungeons currency.
 */
object TriggerPdGainCurrency : Trigger("pd_gain_currency") {
    override val description = "Fires when the player gains a PhantomDungeons currency."

    override val categories = setOf("economy")

    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The amount of currency gained, after boosters and multipliers.",
        TriggerParameter.ALT_VALUE to "The amount of currency gained, before boosters and multipliers.",
        TriggerParameter.TEXT to "The ID of the currency gained."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerCurrencyGainEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerCurrencyGainEvent) {
        val player = event.player ?: return

        dispatchFor(
            player = player,
            value = event.finalAmount,
            altValue = event.originalAmount,
            text = event.currencyId
        )
    }
}
