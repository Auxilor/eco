package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.PanicGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalPanic
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalPanic].
 */
object PanicGoalFactory : EntityGoalFactory<EntityGoalPanic> {
    override fun create(apiGoal: EntityGoalPanic, entity: PathfinderMob): Goal {
        return PanicGoal(
            entity,
            apiGoal.speed
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is PanicGoal
}
