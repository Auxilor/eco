package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalRandomSwimming
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalRandomSwimming].
 */
object RandomSwimmingGoalFactory : EntityGoalFactory<EntityGoalRandomSwimming> {
    override fun create(apiGoal: EntityGoalRandomSwimming, entity: PathfinderMob): Goal {
        return RandomSwimmingGoal(
            entity,
            apiGoal.speed,
            apiGoal.interval
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RandomSwimmingGoal
}
