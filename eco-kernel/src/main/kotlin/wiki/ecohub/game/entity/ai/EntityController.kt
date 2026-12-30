package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Mob
import wiki.ecohub.core.Eco

/**
 * An entity controller allows for adding targets and goals to entities.
 *
 * @param T The wrapped mob.
 */
interface EntityController<T : Mob> {
    /**
     * Add a target goal to the entity.
     *
     * Mutates the instance.
     *
     * @param priority The priority.
     * @param goal     The goal.
     * @return The entity controller.
     */
    fun addTargetGoal(
        priority: Int,
        goal: TargetGoal<in T>
    ): EntityController<T>

    /**
     * Remove all target goals from the entity.
     *
     * Mutates the instance.
     *
     * @return The entity controller.
     */
    fun clearTargetGoals(): EntityController<T>

    /**
     * Remove a target goal from the entity.
     *
     * Mutates the instance.
     *
     * @param goal The goal.
     * @return The entity controller.
     */
    fun removeTargetGoal(goal: TargetGoal<in T>): EntityController<T>

    /**
     * Add an entity goal to the entity.
     *
     * Mutates the instance.
     *
     * @param priority The priority.
     * @param goal     The goal.
     * @return The entity controller.
     */
    fun addEntityGoal(
        priority: Int,
        goal: EntityGoal<in T>
    ): EntityController<T>

    /**
     * Remove an entity goal from the entity.
     *
     * Mutates the instance.
     *
     * @param goal The goal.
     * @return The entity controller.
     */
    fun removeEntityGoal(goal: EntityGoal<in T>): EntityController<T>

    /**
     * Remove all entity goals from the entity.
     *
     * Mutates the instance.
     *
     * @return The entity controller.
     */
    fun clearEntityGoals(): EntityController<T>

    /**
     * Remove all goals from the entity.
     *
     * Mutates the instance.
     *
     * @return The entity controller.
     */
    fun clearAllGoals(): EntityController<T> {
        this.clearTargetGoals()
        return this.clearEntityGoals()
    }

    /**
     * Get the mob back from the controlled entity.
     *
     * Not required to apply changes, as the mob instance will be altered.
     *
     * @return The mob.
     */
    fun getEntity(): T

    /**
     * Factory for entity controllers.
     */
    companion object {
        /**
         * Create an entity controller for an entity in order to modify targets and goals.
         *
         * @param T      The mob type.
         * @param entity The entity.
         * @return The entity controller.
         */
        @JvmStatic
        fun <T : Mob> getFor(entity: T): EntityController<T> = Eco.get().createEntityController(entity)
    }
}
