package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.FollowMobGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalFollowMobs
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalFollowMobs].
 */
object FollowMobsGoalFactory : EntityGoalFactory<EntityGoalFollowMobs> {
    override fun create(apiGoal: EntityGoalFollowMobs, entity: PathfinderMob): Goal {
        return FollowMobGoal(
            entity,
            apiGoal.speed,
            apiGoal.minDistance.toFloat(),
            apiGoal.maxDistance.toFloat(),
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is FollowMobGoal
}
