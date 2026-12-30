package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RandomStrollGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalRandomStroll
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalRandomStroll].
 */
object RandomStrollGoalFactory : EntityGoalFactory<EntityGoalRandomStroll> {
    override fun create(apiGoal: EntityGoalRandomStroll, entity: PathfinderMob): Goal {
        return RandomStrollGoal(
            entity,
            apiGoal.speed,
            apiGoal.interval,
            apiGoal.canDespawn
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RandomStrollGoal
}
