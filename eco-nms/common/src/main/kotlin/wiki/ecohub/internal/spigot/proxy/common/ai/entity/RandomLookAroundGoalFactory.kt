package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalRandomLookAround
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalRandomLookAround].
 */
object RandomLookAroundGoalFactory : EntityGoalFactory<EntityGoalRandomLookAround> {
    override fun create(apiGoal: EntityGoalRandomLookAround, entity: PathfinderMob): Goal {
        return RandomLookAroundGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RandomLookAroundGoal
}
