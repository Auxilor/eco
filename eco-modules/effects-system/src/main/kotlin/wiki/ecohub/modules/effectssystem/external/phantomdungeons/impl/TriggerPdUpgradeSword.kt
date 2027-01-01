package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import me.fergs.phantomdungeons.events.PlayerSwordUpgradeEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.dispatchFor
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `pd_upgrade_sword`.
 *
 * Fires when the player upgrades their PhantomDungeons sword.
 */
object TriggerPdUpgradeSword : Trigger("pd_upgrade_sword") {
    override val description = "Fires when the player upgrades their PhantomDungeons sword."

    override val categories = setOf("player", "item")

    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.VALUE to "The new tier of the sword.",
        TriggerParameter.TEXT to "The ID of the new sword."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.VALUE,
        TriggerParameter.TEXT
    )

    /**
     * Dispatches this trigger from [PlayerSwordUpgradeEvent].
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerSwordUpgradeEvent) {
        dispatchFor(event.player, event.targetTier.toDouble(), text = event.targetSword.skinId)
    }
}
