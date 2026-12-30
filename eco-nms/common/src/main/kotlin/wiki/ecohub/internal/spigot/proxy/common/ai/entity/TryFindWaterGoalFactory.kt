package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalTryFindWater
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalTryFindWater].
 */
object TryFindWaterGoalFactory : EntityGoalFactory<EntityGoalTryFindWater> {
    override fun create(apiGoal: EntityGoalTryFindWater, entity: PathfinderMob): Goal {
        return TryFindWaterGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is TryFindWaterGoal
}
