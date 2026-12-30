package wiki.ecohub.core.scheduler.folia

import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.core.scheduler.EntityTaskContext
import wiki.ecohub.core.scheduler.TaskContext
import java.util.function.Consumer

/**
 * Tasks on a Folia region scheduler.
 *
 * Folia rejects a delay or period below one, while Bukkit accepts zero, so a delay of
 * zero or less collapses to a next-tick task, which is what Bukkit does with it anyway,
 * and a period below one is raised to one, which is also what Bukkit does with it.
 *
 * Loaded only on Folia.
 */
abstract class FoliaTaskContext(
    /**
     * The plugin that owns the tasks.
     */
    protected val plugin: BaseEcoPlugin,
    /**
     * The set of the plugin's live tasks, which new tasks are added to.
     */
    protected val registry: MutableSet<FoliaEcoTask>
) : TaskContext {
    /**
     * Submit a task for the next tick.
     *
     * @param handle The handle of the task.
     * @param task The task.
     * @return The scheduled task, or null if it was refused.
     */
    protected abstract fun schedule(handle: FoliaEcoTask, task: Consumer<ScheduledTask>): ScheduledTask?

    /**
     * Submit a delayed task.
     *
     * @param handle The handle of the task.
     * @param task The task.
     * @param delay The delay, in ticks, at least one.
     * @return The scheduled task, or null if it was refused.
     */
    protected abstract fun scheduleDelayed(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long): ScheduledTask?

    /**
     * Submit a repeating task.
     *
     * @param handle The handle of the task.
     * @param task The task.
     * @param delay The delay before the first run, in ticks, at least one.
     * @param period The period, in ticks, at least one.
     * @return The scheduled task, or null if it was refused.
     */
    protected abstract fun scheduleAtFixedRate(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long, period: Long): ScheduledTask?

    /**
     * Called when a task could not be scheduled.
     */
    protected open fun onUnscheduled() { }

    private fun submit(repeating: Boolean, submitter: (FoliaEcoTask) -> ScheduledTask?): EcoTask {
        val task = FoliaEcoTask(repeating, registry)
        registry.add(task)

        val handle = submitter(task)

        if (handle == null) {
            onUnscheduled()
        }

        task.bind(handle)

        return task
    }

    override fun run(runnable: Runnable): EcoTask = submit(false) { task -> schedule(task, task.wrap(runnable)) }

    override fun runLater(runnable: Runnable, ticksLater: Long): EcoTask {
        if (ticksLater <= 0) {
            return run(runnable)
        }

        return submit(false) { task -> scheduleDelayed(task, task.wrap(runnable), ticksLater) }
    }

    override fun runTimer(runnable: Runnable, delay: Long, repeat: Long): EcoTask =
        submit(true) { task ->
            scheduleAtFixedRate(
                handle = task,
                task = task.wrap(runnable),
                delay = delay.coerceAtLeast(1),
                period = repeat.coerceAtLeast(1)
            )
        }

    override fun runTimer(runnable: Consumer<EcoTask>, delay: Long, repeat: Long): EcoTask =
        submit(true) { task ->
            scheduleAtFixedRate(
                handle = task,
                task = task.wrapSelf(runnable),
                delay = delay.coerceAtLeast(1),
                period = repeat.coerceAtLeast(1)
            )
        }
}

/**
 * Tasks on Folia's global region: plugin state, configs, databases.
 *
 * Loaded only on Folia.
 */
class FoliaGlobalTaskContext(
    plugin: BaseEcoPlugin,
    registry: MutableSet<FoliaEcoTask>
) : FoliaTaskContext(plugin, registry) {
    override fun schedule(handle: FoliaEcoTask, task: Consumer<ScheduledTask>): ScheduledTask =
        Bukkit.getGlobalRegionScheduler().run(plugin, task)

    override fun scheduleDelayed(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long): ScheduledTask =
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, task, delay)

    override fun scheduleAtFixedRate(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long, period: Long): ScheduledTask =
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task, delay, period)
}

/**
 * Tasks on the Folia region owning one chunk: blocks and world state.
 *
 * Always addresses the region by chunk coordinates rather than by [Location],
 * so there is one code path regardless of how the caller named the place.
 *
 * Loaded only on Folia.
 */
class FoliaRegionTaskContext(
    plugin: BaseEcoPlugin,
    registry: MutableSet<FoliaEcoTask>,
    private val world: World,
    private val chunkX: Int,
    private val chunkZ: Int
) : FoliaTaskContext(plugin, registry) {
    override fun schedule(handle: FoliaEcoTask, task: Consumer<ScheduledTask>): ScheduledTask =
        Bukkit.getRegionScheduler().run(plugin, world, chunkX, chunkZ, task)

    override fun scheduleDelayed(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long): ScheduledTask =
        Bukkit.getRegionScheduler().runDelayed(plugin, world, chunkX, chunkZ, task, delay)

    override fun scheduleAtFixedRate(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long, period: Long): ScheduledTask =
        Bukkit.getRegionScheduler().runAtFixedRate(plugin, world, chunkX, chunkZ, task, delay, period)
}

/**
 * Tasks on the Folia region owning an entity, following it as it moves.
 *
 * Folia returns null instead of a task when the entity is already gone, and does not run
 * the retirement action in that case. Callers should not have to tell those two flavours
 * of retirement apart, so this fires the action itself and hands back a cancelled task.
 *
 * Loaded only on Folia.
 */
class FoliaEntityTaskContext(
    plugin: BaseEcoPlugin,
    registry: MutableSet<FoliaEcoTask>,
    private val entity: Entity,
    private val retired: Runnable = Runnable { }
) : FoliaTaskContext(plugin, registry), EntityTaskContext {
    private val native = entity

    override fun onRetired(onRetired: Runnable): EntityTaskContext =
        FoliaEntityTaskContext(plugin, registry, entity, onRetired)

    override fun onUnscheduled() {
        retired.run()
    }

    override fun schedule(handle: FoliaEcoTask, task: Consumer<ScheduledTask>): ScheduledTask? =
        native.scheduler.run(plugin, task, handle.wrapRetired(retired))

    override fun scheduleDelayed(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long): ScheduledTask? =
        native.scheduler.runDelayed(plugin, task, handle.wrapRetired(retired), delay)

    override fun scheduleAtFixedRate(handle: FoliaEcoTask, task: Consumer<ScheduledTask>, delay: Long, period: Long): ScheduledTask? =
        native.scheduler.runAtFixedRate(plugin, task, handle.wrapRetired(retired), delay, period)
}
