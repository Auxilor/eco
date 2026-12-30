package wiki.ecohub.core.event

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.potion.PotionEffectType
import java.text.DecimalFormat
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import com.destroystokyo.paper.event.player.PlayerJumpEvent as PaperPlayerJumpEvent

private const val VELOCITY_PER_JUMP_BOOST = 0.1f

/**
 * Fires [PlayerJumpEvent] on Spigot, by detecting jumps from move events.
 *
 * A jump is a move off the ground whose upward velocity matches the jump velocity, including jump boost. mcMMO fake events are ignored.
 */
@Suppress("DEPRECATION")
class PlayerJumpListenersSpigot : Listener {
    /**
     * Detect a jump.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun onJump(event: PlayerMoveEvent) {
        if (event.isMcmmoFake()) {
            return
        }
        val player = event.player
        if (player.velocity.y > 0) {
            var jumpVelocity = 0.42f
            player.getPotionEffect(PotionEffectType.JUMP_BOOST)?.let { effect ->
                jumpVelocity += (effect.amplifier.toFloat() + 1) * VELOCITY_PER_JUMP_BOOST
            }
            jumpVelocity = FORMAT.format(jumpVelocity.toDouble()).replace(oldChar = ',', newChar = '.').toFloat()
            val hasLeftGround = !player.isOnGround && PREVIOUS_PLAYERS_ON_GROUND.contains(player.uniqueId)
            val isClimbing = player.location.block.type == Material.LADDER

            if (hasLeftGround && !isClimbing && player.velocity.y.toFloat().compareTo(jumpVelocity) == 0) {
                Bukkit.getPluginManager().callEvent(PlayerJumpEvent(event))
            }
        }
        if (player.isOnGround) {
            PREVIOUS_PLAYERS_ON_GROUND.add(player.uniqueId)
        } else {
            PREVIOUS_PLAYERS_ON_GROUND.remove(player.uniqueId)
        }
    }

    /**
     * Static members of [PlayerJumpListenersSpigot].
     */
    companion object {
        private val PREVIOUS_PLAYERS_ON_GROUND: MutableSet<UUID> = ConcurrentHashMap.newKeySet()
        private val FORMAT = DecimalFormat("0.00")

        private const val MCMMO_FAKE_EVENT = "com.gmail.nossr50.events.fake.FakeEvent"

        // Per event class, as move events are fired constantly.
        private val IS_MCMMO_FAKE = ConcurrentHashMap<Class<*>, Boolean>()

        /**
         * If this is one of the fake events mcMMO fires internally, found by name so mcMMO
         * doesn't need to be present.
         */
        private fun Event.isMcmmoFake(): Boolean =
            IS_MCMMO_FAKE.computeIfAbsent(javaClass) { clazz ->
                generateSequence<Class<*>>(clazz) { it.superclass }
                    .flatMap { sequenceOf(it) + it.interfaces.asSequence() }
                    .any { it.name == MCMMO_FAKE_EVENT }
            }
    }
}

/**
 * Fires [PlayerJumpEvent] on Paper, from Paper's own jump event.
 */
class PlayerJumpListenersPaper : Listener {
    /**
     * Fire the jump event.
     *
     * @param event The Paper jump event.
     */
    @EventHandler(ignoreCancelled = true)
    fun onJump(event: PaperPlayerJumpEvent) {
        Bukkit.getPluginManager().callEvent(
            PlayerJumpEvent(
                PlayerMoveEvent(event.player, event.from, event.to)
            )
        )
    }
}
