package wiki.ecohub.modules.effectssystem.internal.effect.projectile

import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.ProjectileLaunchEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.isInLoadedChunk
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Makes all projectiles the player fires travel in a straight line, unaffected by gravity.
 */
object EffectAntigravityProjectile : Effect<NoCompileData>("antigravity_projectile") {
    override val description = "Makes all projectiles the player fires travel in a straight line, unaffected by gravity."
    override val categories = setOf("combat")
    private val players = ConcurrentHashMap<UUID, MutableList<UUID>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        players.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(identifiers.uuid)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        players[dispatcher.uuid]?.remove(identifiers.uuid)
    }

    /**
     * Turns off gravity for projectiles shot by players with this effect active.
     *
     * Gravity comes back if the projectile reaches an unloaded or unreachable location.
     *
     * @param event The launch event.
     */
    @EventHandler
    fun handle(event: ProjectileLaunchEvent) {
        val player = event.entity.shooter as? Player ?: return
        if (players[player.uniqueId].isNullOrEmpty()) return
        val projectile = event.entity
        projectile.setGravity(false)
        val launchSpeed = projectile.velocity.length()
        plugin.scheduler.onEntity(projectile).runTimer(runnable = { task ->
            if (!keepFlying(projectile, launchSpeed)) {
                task.cancel()
            }
        }, delay = 0L, repeat = 1L)
    }

    private fun keepFlying(projectile: Projectile, launchSpeed: Double): Boolean {
        if (projectile.isDead || projectile.isOnGround) {
            return false
        }

        val velocity = projectile.velocity
        val next = projectile.location.add(velocity)

        if (!next.isReachable() || !next.isInLoadedChunk) {
            projectile.setGravity(true)
            return false
        }

        val currentSpeed = velocity.length()

        if (currentSpeed > 0) {
            projectile.velocity = velocity.multiply(launchSpeed / currentSpeed)
        }

        return true
    }
}
