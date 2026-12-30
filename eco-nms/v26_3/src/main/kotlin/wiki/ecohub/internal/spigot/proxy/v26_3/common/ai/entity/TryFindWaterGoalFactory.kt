package wiki.ecohub.internal.spigot.proxy.v26_3.common.ai.entity

import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.TryFindLiquidGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalTryFindWater
import wiki.ecohub.internal.spigot.proxy.v26_2.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalTryFindWater].
 */
object TryFindWaterGoalFactory : EntityGoalFactory<EntityGoalTryFindWater> {
    override fun create(apiGoal: EntityGoalTryFindWater, entity: PathfinderMob): Goal {
        return TryFindLiquidGoal(
            entity,
            FluidTags.WATER
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is TryFindLiquidGoal
}
