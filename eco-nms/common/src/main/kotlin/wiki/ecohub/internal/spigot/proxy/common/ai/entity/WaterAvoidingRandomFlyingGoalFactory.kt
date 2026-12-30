package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalWaterAvoidingRandomFlying
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalWaterAvoidingRandomFlying].
 */
object WaterAvoidingRandomFlyingGoalFactory : EntityGoalFactory<EntityGoalWaterAvoidingRandomFlying> {
    override fun create(apiGoal: EntityGoalWaterAvoidingRandomFlying, entity: PathfinderMob): Goal {
        return WaterAvoidingRandomFlyingGoal(
            entity,
            apiGoal.speed
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is WaterAvoidingRandomFlyingGoal
}
