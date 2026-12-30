package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import wiki.ecohub.core.event.DropQueuePushEvent
import wiki.ecohub.core.event.NaturalExpGainEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect
import kotlin.math.ceil

/**
 * Multiplies the amount of XP the player gains from natural sources and telekinesis drops.
 *
 * Reads `multiplier`.
 */
object EffectXpMultiplier : MultiplierEffect("xp_multiplier") {
    override val description = "Multiplies the amount of XP the player gains from natural sources and telekinesis drops."
    override val categories = setOf("economy")

    /**
     * Multiplies natural XP gains, rounded up.
     *
     * @param event The natural XP gain event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: NaturalExpGainEvent) {
        val player = event.expChangeEvent.player

        val multiplier = getMultiplier(player.toDispatcher())

        event.expChangeEvent.amount = ceil(event.expChangeEvent.amount * multiplier).toInt()
    }

    /**
     * Multiplies XP pushed through a telekinetic drop queue, rounded up.
     *
     * @param event The drop queue push event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: DropQueuePushEvent) {
        if (!event.isTelekinetic) return

        val player = event.player

        val multiplier = getMultiplier(player.toDispatcher())

        event.xp = ceil(event.xp * multiplier).toInt()
    }
}
