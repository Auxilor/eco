package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Mob

/**
 * A goal for entity AI.
 *
 * @param T The type of mob that the goal can be applied to.
 */
interface EntityGoal<T : Mob> : Goal<T> {
    override fun addToEntity(entity: T, priority: Int): T {
        return EntityController.getFor(entity)
            .addEntityGoal(priority, this)
            .getEntity()
    }
}
