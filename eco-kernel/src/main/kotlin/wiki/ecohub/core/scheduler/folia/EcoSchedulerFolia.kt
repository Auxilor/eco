package wiki.ecohub.core.scheduler.folia

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.scheduler.AsyncTaskContext
import wiki.ecohub.core.scheduler.EntityTaskContext
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.core.scheduler.TaskContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.floor

private const val CHUNK_SHIFT = 4

/**
 * The scheduler for Folia.
 *
 * Every task submitted is registered here, because Folia's region and entity schedulers
 * offer no way to cancel a plugin's tasks in bulk, so [cancelAll] has nothing to delegate
 * to for those.
 *
 * Loaded only on Folia: this class names Folia types, so touching it on Spigot would fail
 * to link.
 */
class EcoSchedulerFolia(
    private val plugin: BaseEcoPlugin
) : Scheduler {
    private val registry: MutableSet<FoliaEcoTask> = ConcurrentHashMap.newKeySet()

    private val global = FoliaGlobalTaskContext(plugin, registry)
    private val async = FoliaAsyncTaskContext(plugin, registry)

    override fun global(): TaskContext = global

    override fun atLocation(location: Location): TaskContext = FoliaRegionTaskContext(
        plugin,
        registry,
        world = requireNotNull(location.world) { "Cannot schedule at a location with no world" },
        chunkX = floor(location.x).toInt() shr CHUNK_SHIFT,
        chunkZ = floor(location.z).toInt() shr CHUNK_SHIFT
    )

    override fun atChunk(world: World, chunkX: Int, chunkZ: Int): TaskContext =
        FoliaRegionTaskContext(plugin, registry, world, chunkX, chunkZ)

    override fun onEntity(entity: Entity): EntityTaskContext =
        FoliaEntityTaskContext(plugin, registry, entity)

    override fun async(): AsyncTaskContext = async

    override fun cancelAll() {
        for (task in registry) {
            task.cancel()
        }

        registry.clear()

        Bukkit.getGlobalRegionScheduler().cancelTasks(plugin)
        Bukkit.getAsyncScheduler().cancelTasks(plugin)
    }
}
