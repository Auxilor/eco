package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalFloat
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalFloat].
 */
object FloatGoalFactory : EntityGoalFactory<EntityGoalFloat> {
    override fun create(apiGoal: EntityGoalFloat, entity: PathfinderMob): Goal {
        return FloatGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is FloatGoal
}
