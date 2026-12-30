package wiki.ecohub.modules.effectssystem.external.paper.impl

import com.destroystokyo.paper.event.player.PlayerElytraBoostEvent
import org.bukkit.event.EventHandler
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.ChanceMultiplierEffect

/**
 * Effect `elytra_boost_save_chance`.
 *
 * Gives a percentage chance that a firework used for an elytra boost will not be consumed.
 */
object EffectElytraBoostSaveChance : ChanceMultiplierEffect("elytra_boost_save_chance") {
    override val description = "Gives a percentage chance that a firework used for an elytra boost will not be consumed."
    override val categories = setOf("movement")

    /**
     * Stops the firework being consumed when the chance passes.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerElytraBoostEvent) {
        val player = event.player

        if (passesChance(player.toDispatcher())) {
            event.setShouldConsume(false)
        }
    }
}
