package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.FollowBoatGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalFollowBoats
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalFollowBoats].
 */
object FollowBoatsGoalFactory : EntityGoalFactory<EntityGoalFollowBoats> {
    override fun create(apiGoal: EntityGoalFollowBoats, entity: PathfinderMob): Goal {
        return FollowBoatGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is FollowBoatGoal
}
