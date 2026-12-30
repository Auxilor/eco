package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Mob

/**
 * A generic goal for entity AI.
 *
 * @param T The type of mob that the goal can be applied to.
 */
fun interface Goal<T : Mob> {
    /**
     * Add the goal to an entity.
     *
     * The lower the priority, the higher up the execution order; so
     * priority 0 will execute first. Lower priority (higher number) goals
     * will only execute if all higher priority goals are stopped.
     *
     * @param entity   The entity.
     * @param priority The priority.
     * @return The entity, modified.
     */
    fun addToEntity(entity: T, priority: Int): T
}
