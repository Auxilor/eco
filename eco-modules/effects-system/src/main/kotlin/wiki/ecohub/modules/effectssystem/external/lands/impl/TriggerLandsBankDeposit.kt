package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.land.bank.LandBankDepositEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player deposits money into a Lands bank.
 *
 * Registered as the `lands_bank_deposit` trigger.
 */
object TriggerLandsBankDeposit : Trigger("lands_bank_deposit") {
    override val description = "Fires when the player deposits money into a Lands bank."

    override val categories = setOf("economy")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The amount deposited.",
        TriggerParameter.ALT_VALUE to "The new bank balance after the deposit."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Handles `LandBankDepositEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: LandBankDepositEvent) {
        val landPlayer = event.landPlayer ?: return
        val player = Bukkit.getServer().getPlayer(landPlayer.uid) ?: return
        val location = player.location
        val value = event.value
        val balance = event.land.balance

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                event = event,
                location = location,
                value = value,
                altValue = balance + value
            )
        )
    }
}
