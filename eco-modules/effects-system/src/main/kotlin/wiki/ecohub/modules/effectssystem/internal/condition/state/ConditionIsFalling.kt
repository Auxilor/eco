package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Entity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val FALLING_VELOCITY = -0.1

/**
 * Passes when the entity has a significant downward velocity, indicating it is falling.
 *
 * Registered as the `is_falling` condition.
 */
object ConditionIsFalling : Condition<NoCompileData>("is_falling") {
    private val fallingPlayers = ConcurrentHashMap.newKeySet<UUID>()

    override val description = "Passes when the entity has a significant downward velocity, indicating it is falling."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Detected via a downward Y-velocity threshold rather than a falling flag — may briefly trigger at the apex of a jump."
    )

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<Entity>() ?: return false

        return isFalling(entity)
    }

    private fun isFalling(entity: Entity) = entity.velocity.y < FALLING_VELOCITY

    /**
     * Tracks whether the moving player is falling and re-evaluates their effects when that changes.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerMoveEvent) {
        val player = event.player

        val changed = if (isFalling(player)) {
            fallingPlayers.add(player.uniqueId)
        } else {
            fallingPlayers.remove(player.uniqueId)
        }

        if (changed) {
            player.toDispatcher().updateEffects()
        }
    }

    /**
     * Stops tracking the falling state of a player who leaves.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PlayerQuitEvent) {
        fallingPlayers.remove(event.player.uniqueId)
    }
}
