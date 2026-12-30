package wiki.ecohub.core.scheduler

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.ownsGlobal
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.isOwned
import wiki.ecohub.game.world.isOwned
import java.util.concurrent.CompletableFuture

/**
 * Runs code on the thread that owns what it touches.
 *
 * On Folia the world is split into regions, each ticked on its own thread, and an entity or block may only be
 * touched from the thread of the region it is in. Paper has the same scheduling API but every region is the main
 * thread, and Spigot has only the main thread, so on both everything is owned by the main thread.
 *
 * Each run happens straight away when the current thread already owns the target, and is scheduled otherwise.
 */
object RegionService {
    /**
     * If the current thread may touch server-wide state, such as the time or the weather.
     */
    fun isGlobalOwned(): Boolean = Bukkit.getServer().ownsGlobal()

    /**
     * Runs [action] on the thread that owns server-wide state, completing with its result.
     */
    fun <T> runGlobal(action: () -> T): CompletableFuture<T> {
        if (isGlobalOwned()) {
            return completed(action)
        }

        val future = CompletableFuture<T>()
        if (Platform.current.isPaper) {
            Bukkit.getGlobalRegionScheduler().run(plugin) { future.completeWith(action) }
        } else {
            plugin.scheduler.global().run { future.completeWith(action) }
        }
        return future
    }

    /**
     * If the current thread may touch [entity].
     */
    fun isOwned(entity: Entity): Boolean = entity.isOwned()

    /**
     * If the current thread may touch the block at [location].
     */
    fun isOwned(location: Location): Boolean = location.isOwned()

    /**
     * Runs [action] on the thread that owns [entity], completing with its result, or with null if the entity
     * is removed before it can run.
     *
     * Implementation notes:
     * - `val scheduled = entity.scheduler.run(plugin, { future.completeWith(act...`: The retired callback runs instead when the entity is removed before the task
     */
    fun <T> run(entity: Entity, action: () -> T): CompletableFuture<T?> {
        if (isOwned(entity)) {
            return if (entity.isValid) completed(action) else CompletableFuture.completedFuture(null)
        }

        val future = CompletableFuture<T?>()
        if (Platform.current.isPaper) {
            val scheduled = entity.scheduler.run(plugin, { future.completeWith(action) }, { future.complete(null) })
            if (scheduled == null) {
                future.complete(null)
            }
        } else {
            plugin.scheduler.global().run {
                if (entity.isValid) future.completeWith(action) else future.complete(null)
            }
        }
        return future
    }

    /**
     * Runs [action] on the thread that owns the block at [location], completing with its result.
     */
    fun <T> run(location: Location, action: () -> T): CompletableFuture<T> {
        if (isOwned(location)) {
            return completed(action)
        }

        val future = CompletableFuture<T>()
        if (Platform.current.isPaper) {
            Bukkit.getRegionScheduler().run(plugin, location) { future.completeWith(action) }
        } else {
            plugin.scheduler.global().run { future.completeWith(action) }
        }
        return future
    }

    private fun <T> completed(action: () -> T): CompletableFuture<T> = CompletableFuture<T>().apply { completeWith(action) }

    private fun <T> CompletableFuture<in T>.completeWith(action: () -> T) {
        runCatching(action).fold(::complete, ::completeExceptionally)
    }
}
