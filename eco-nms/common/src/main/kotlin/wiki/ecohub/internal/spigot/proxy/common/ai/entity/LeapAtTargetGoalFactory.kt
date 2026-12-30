package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalLeapAtTarget
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalLeapAtTarget].
 */
object LeapAtTargetGoalFactory : EntityGoalFactory<EntityGoalLeapAtTarget> {
    override fun create(apiGoal: EntityGoalLeapAtTarget, entity: PathfinderMob): Goal {
        return LeapAtTargetGoal(
            entity,
            apiGoal.velocity.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is LeapAtTargetGoal
}
