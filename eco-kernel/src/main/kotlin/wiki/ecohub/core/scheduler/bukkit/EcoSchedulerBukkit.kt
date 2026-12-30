package wiki.ecohub.core.scheduler.bukkit

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.scheduler.AsyncTaskContext
import wiki.ecohub.core.scheduler.EntityTaskContext
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.core.scheduler.TaskContext

/**
 * The scheduler for Paper and Spigot.
 *
 * There is one thread, so every context resolves to the same [BukkitTaskContext] and the
 * contexts are allocated once. Behaviour is identical to calling [Bukkit.getScheduler]
 * directly, which is the point: this is the path 99% of servers take.
 */
class EcoSchedulerBukkit(
    private val plugin: BaseEcoPlugin
) : Scheduler {
    private val sync = BukkitTaskContext(plugin)
    private val entity = BukkitEntityTaskContext(sync)
    private val async = BukkitAsyncTaskContext(plugin)

    override fun global(): TaskContext = sync

    override fun atLocation(location: Location): TaskContext = sync

    override fun atChunk(world: World, chunkX: Int, chunkZ: Int): TaskContext = sync

    override fun onEntity(entity: Entity): EntityTaskContext = this.entity

    override fun async(): AsyncTaskContext = async

    override fun cancelAll() {
        Bukkit.getScheduler().cancelTasks(plugin)
    }
}
