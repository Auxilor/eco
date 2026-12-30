package wiki.ecohub.game.world

import org.bukkit.Location
import org.bukkit.entity.Entity
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.scheduler.RegionService
import wiki.ecohub.game.entity.teleportRegionAware
import java.util.concurrent.CompletableFuture

/**
 * Teleports entities from any thread, completing once the teleport has happened.
 *
 * Locations are read on the thread that owns the entity, through [RegionService]. Paper's asynchronous
 * teleport moves entities between Folia's regions safely; Spigot has none, so teleports run on the main thread.
 */
object TeleportationService {
    /**
     * Teleports [entity] to [location], completing with whether it succeeded.
     */
    fun teleport(entity: Entity, location: Location): CompletableFuture<Boolean> =
        teleportEntityToLocation(entity, location)

    /**
     * Teleports every one of [entities] to [location], completing with whether all of them succeeded.
     */
    fun teleport(entities: Collection<Entity>, location: Location): CompletableFuture<Boolean> =
        all(entities.map { teleportEntityToLocation(it, location) })

    /**
     * Teleports [entity] to where [target] is standing, completing with whether it succeeded.
     */
    fun teleport(entity: Entity, target: Entity): CompletableFuture<Boolean> =
        teleport(listOf(entity), target)

    /**
     * Teleports every one of [entities] to where [target] is standing, completing with whether all of them
     * succeeded; fails for all of them if [target] is removed first.
     */
    fun teleport(entities: Collection<Entity>, target: Entity): CompletableFuture<Boolean> =
        locationOf(target).thenCompose { teleportToDestination(entities, it) }

    private fun teleportToDestination(entities: Collection<Entity>, destination: Location?): CompletableFuture<Boolean> {
        destination ?: return CompletableFuture.completedFuture(false)

        return all(entities.map { teleportEntityToLocation(it, destination) })
    }

    private fun teleportEntityToLocation(entity: Entity, location: Location): CompletableFuture<Boolean> {
        if (Platform.current.isPaper) {
            return entity.teleportAsync(location)
        }
        return RegionService.run(entity) { entity.teleportRegionAware(location) }.thenApply { it == true }
    }

    // Reads where the entity is on the thread that owns it, or null if it was removed before then
    private fun locationOf(entity: Entity): CompletableFuture<Location?> = RegionService.run(entity) { entity.location }

    private fun all(futures: List<CompletableFuture<Boolean>>): CompletableFuture<Boolean> =
        futures.fold(CompletableFuture.completedFuture(true)) { all, future ->
            all.thenCombine(future) { areAllDone, isDone -> areAllDone && isDone }
        }
}
