package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.BreathAirGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalBreatheAir
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalBreatheAir].
 */
object BreatheAirGoalFactory : EntityGoalFactory<EntityGoalBreatheAir> {
    override fun create(apiGoal: EntityGoalBreatheAir, entity: PathfinderMob): Goal {
        return BreathAirGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is BreathAirGoal
}
