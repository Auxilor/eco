package wiki.ecohub.modules.effectssystem.external.jobs.impl

import com.gamingmesh.jobs.api.JobsPrePaymentEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Effect `jobs_money_multiplier`.
 *
 * Multiplies money earned from Jobs while the holder is active.
 */
object EffectJobsMoneyMultiplier : MultiplierEffect("jobs_money_multiplier") {
    override val description = "Multiplies money earned from Jobs while the holder is active."
    override val categories = setOf("economy")

    /**
     * Applies the active multiplier to [JobsPrePaymentEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: JobsPrePaymentEvent) {
        val player = event.player.player ?: return

        event.amount *= getMultiplier(player.toDispatcher())
    }
}
