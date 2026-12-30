package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalWaterAvoidingRandomStroll
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalWaterAvoidingRandomStroll].
 */
object WaterAvoidingRandomStrollGoalFactory : EntityGoalFactory<EntityGoalWaterAvoidingRandomStroll> {
    override fun create(apiGoal: EntityGoalWaterAvoidingRandomStroll, entity: PathfinderMob): Goal {
        return WaterAvoidingRandomStrollGoal(
            entity,
            apiGoal.speed,
            apiGoal.chance.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is WaterAvoidingRandomStrollGoal
}

