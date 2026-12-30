package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.events.land.bank.LandBankWithdrawEvent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Fires when the player withdraws money from a Lands bank.
 *
 * Registered as the `lands_bank_withdraw` trigger.
 */
object TriggerLandsBankWithdraw : Trigger("lands_bank_withdraw") {
    override val description = "Fires when the player withdraws money from a Lands bank."

    override val categories = setOf("economy")

    override val additionalInfo = listOf("Requires Lands to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The amount withdrawn.",
        TriggerParameter.ALT_VALUE to "The new bank balance after the withdrawal."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.ALT_VALUE
    )

    /**
     * Handles `LandBankWithdrawEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: LandBankWithdrawEvent) {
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
                altValue = balance - value
            )
        )
    }
}
