package wiki.ecohub.core.scheduler

import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Entity

/**
 * Schedules tasks for a plugin.
 *
 * Tasks are submitted through a context, which says what the task is allowed to touch.
 * On Paper and Spigot every context is the main thread. On Folia the context decides
 * which thread the task runs on, and a task that touches data outside its context will
 * fail, so pick the context that owns the data:
 * - [global] for data owned by nothing in particular: configs, databases, plugin state.
 * - [at] for blocks and world state.
 * - [on] for entities, including players and their inventories.
 * - [async] for work that touches neither.
 */
interface Scheduler {
    /**
     * Get the context for tasks with no region affinity.
     *
     * @return The context.
     */
    fun global(): TaskContext

    /**
     * Get the context for tasks touching blocks or world state at a location.
     *
     * @param location The location.
     * @return The context.
     */
    fun atLocation(location: Location): TaskContext

    /**
     * Get the context for tasks touching blocks or world state in a chunk.
     *
     * @param world  The world.
     * @param chunkX The chunk x coordinate.
     * @param chunkZ The chunk z coordinate.
     * @return The context.
     */
    fun atChunk(world: World, chunkX: Int, chunkZ: Int): TaskContext

    /**
     * Get the context for tasks touching an entity. The context follows the entity if it
     * moves between regions.
     *
     * @param entity The entity.
     * @return The context.
     */
    fun onEntity(entity: Entity): EntityTaskContext

    /**
     * Get the context for tasks that touch neither world nor entity state.
     *
     * @return The context.
     */
    fun async(): AsyncTaskContext

    /**
     * Cancel every task submitted through this scheduler.
     */
    fun cancelAll()
}
