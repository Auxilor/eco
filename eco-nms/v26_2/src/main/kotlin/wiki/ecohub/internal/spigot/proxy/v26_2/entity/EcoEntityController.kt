package wiki.ecohub.internal.spigot.proxy.v26_2.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.CustomGoal
import wiki.ecohub.game.entity.ai.EntityController
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.internal.spigot.proxy.v26_1_2.common.ai.CustomGoalFactory
import wiki.ecohub.internal.spigot.proxy.v26_1_2.common.ai.getGoalFactory
import wiki.ecohub.internal.spigot.proxy.v26_1_2.common.toPathfinderMob

/**
 * [EntityController] that adds and removes goals on the NMS mob's goal selectors.
 *
 * Does nothing for mobs that are not pathfinder mobs.
 *
 * @param T The type of the mob.
 * @param handle The mob.
 */
class EcoEntityController<T : Mob>(
    private val handle: T
) : EntityController<T> {
    override fun addEntityGoal(priority: Int, goal: EntityGoal<in T>): EntityController<T> {
        val nms = getNms() ?: return this

        nms.getGoalSelector().addGoal(
            priority,
            goal.getGoalFactory()?.create(goal, nms) ?: return this
        )

        return this
    }

    override fun removeEntityGoal(goal: EntityGoal<in T>): EntityController<T> {
        val nms = getNms() ?: return this

        val predicate: (Goal) -> Boolean = if (goal is CustomGoal<*>) {
            { CustomGoalFactory.isGoalOfType(it, goal) }
        } else {
            { goal.getGoalFactory()?.isGoalOfType(it) == true }
        }

        for (wrapped in nms.getGoalSelector().availableGoals.toSet()) {
            if (predicate(wrapped.goal)) {
                nms.getGoalSelector().removeGoal(wrapped.goal)
            }
        }

        return this
    }

    override fun clearEntityGoals(): EntityController<T> {
        val nms = getNms() ?: return this
        nms.getGoalSelector().availableGoals.clear()
        return this
    }

    override fun addTargetGoal(priority: Int, goal: TargetGoal<in T>): EntityController<T> {
        val nms = getNms() ?: return this

        nms.targetSelector.addGoal(
            priority, goal.getGoalFactory()?.create(goal, nms) ?: return this
        )

        return this
    }

    override fun removeTargetGoal(goal: TargetGoal<in T>): EntityController<T> {
        val nms = getNms() ?: return this

        val predicate: (Goal) -> Boolean = if (goal is CustomGoal<*>) {
            { CustomGoalFactory.isGoalOfType(it, goal) }
        } else {
            { goal.getGoalFactory()?.isGoalOfType(it) == true }
        }

        for (wrapped in nms.targetSelector.availableGoals.toSet()) {
            if (predicate(wrapped.goal)) {
                nms.targetSelector.removeGoal(wrapped.goal)
            }
        }

        return this
    }

    override fun clearTargetGoals(): EntityController<T> {
        val nms = getNms() ?: return this
        nms.targetSelector.availableGoals.clear()
        return this
    }

    private fun getNms(): PathfinderMob? = handle.toPathfinderMob()

    override fun getEntity(): T = handle
}
