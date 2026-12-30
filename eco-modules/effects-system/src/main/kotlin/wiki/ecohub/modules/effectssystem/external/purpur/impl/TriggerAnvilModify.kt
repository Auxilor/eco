package wiki.ecohub.modules.effectssystem.external.purpur.impl

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.purpurmc.purpur.event.inventory.AnvilTakeResultEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Trigger `anvil_modify`.
 *
 * Fires when the player takes a modified item from an anvil.
 */
object TriggerAnvilModify : Trigger("anvil_modify") {
    override val description = "Fires when the player takes a modified item from an anvil."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf("Requires Purpur to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The resulting item after the anvil operation.",
        TriggerParameter.VALUE to "The experience level cost of the anvil operation."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    private val playerCosts = ConcurrentHashMap<UUID, Int>()

    // Capture the cost when the result is prepared
    /**
     * Stores the anvil repair cost for the viewing player.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun onPrepare(event: PrepareAnvilEvent) {
        val player = event.viewers.firstOrNull() as? Player ?: return

        @Suppress("DEPRECATION", "REMOVAL")
        playerCosts[player.uniqueId] = event.inventory.repairCost
    }

    // Fire trigger when item is actually taken
    /**
     * Dispatches this trigger from [AnvilTakeResultEvent], with the stored repair cost as the value.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun onTake(event: AnvilTakeResultEvent) {
        val player = event.player
        @Suppress("USELESS_ELVIS")
        val result = event.result ?: return

        val cost = playerCosts.remove(player.uniqueId) ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = result,
                value = cost.toDouble()
            )
        )
    }
}
