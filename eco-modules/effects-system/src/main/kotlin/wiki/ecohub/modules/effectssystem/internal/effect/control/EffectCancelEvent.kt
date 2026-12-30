package wiki.ecohub.modules.effectssystem.internal.effect.control

import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Cancels the triggering event.
 */
object EffectCancelEvent : Effect<NoCompileData>("cancel_event") {
    override val description = "Cancels the triggering event."
    override val categories = setOf("meta")
    override val additionalInfo = listOf("Requires a trigger that provides a cancellable EVENT.")

    override val supportsDelay = false

    override val runOrder = RunOrder.START

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? Cancellable ?: return false
        event.isCancelled = true

        if (event is PlayerInteractEvent) {
            event.setUseItemInHand(Event.Result.DENY)
            event.setUseInteractedBlock(Event.Result.DENY)
            event.player.updateInventory()
        }

        return true
    }
}
