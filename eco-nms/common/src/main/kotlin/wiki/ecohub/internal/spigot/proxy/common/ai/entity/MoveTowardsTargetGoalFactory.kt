package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveTowardsTarget
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalMoveTowardsTarget].
 */
object MoveTowardsTargetGoalFactory : EntityGoalFactory<EntityGoalMoveTowardsTarget> {
    override fun create(apiGoal: EntityGoalMoveTowardsTarget, entity: PathfinderMob): Goal {
        return MoveTowardsTargetGoal(
            entity,
            apiGoal.speed,
            apiGoal.maxDistance.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is MoveTowardsTargetGoal
}
