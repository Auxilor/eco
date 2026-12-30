package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerFishEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiplierEffect

/**
 * Multiplies the speed at which caught fish or entities are reeled in.
 *
 * Reads `multiplier`.
 */
object EffectReelSpeedMultiplier : MultiplierEffect("reel_speed_multiplier") {
    override val description = "Multiplies the speed at which caught fish or entities are reeled in."
    override val categories = setOf("player")
    @EventHandler(
        priority = EventPriority.HIGH,
        ignoreCancelled = true
    )
    /**
     * Pulls a caught fish or entity towards the player at a speed scaled by the multiplier.
     *
     * @param event The fish event.
     */
    fun handle(event: PlayerFishEvent) {
        if (!(event.state == PlayerFishEvent.State.CAUGHT_FISH || event.state == PlayerFishEvent.State.CAUGHT_ENTITY)) {
            return
        }

        val player = event.player

        val multiplier = getMultiplier(player.toDispatcher())

        if (multiplier == 1.0) {
            return
        }

        val vector = player.eyeLocation.toVector()
            .clone()
            .subtract(event.caught?.run { location.toVector() } ?: return)
            .normalize()
            .multiply(multiplier)

        val caught = event.caught ?: return

        plugin.scheduler.onEntity(caught).run {
            caught.velocity = vector
        }
    }
}
