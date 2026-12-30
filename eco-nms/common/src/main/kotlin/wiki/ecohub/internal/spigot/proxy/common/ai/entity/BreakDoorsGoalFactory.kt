package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.BreakDoorGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalBreakDoors
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalBreakDoors].
 */
object BreakDoorsGoalFactory : EntityGoalFactory<EntityGoalBreakDoors> {
    override fun create(apiGoal: EntityGoalBreakDoors, entity: PathfinderMob): Goal {
        return BreakDoorGoal(
            entity,
            apiGoal.ticks
        ) { true }
    }

    override fun isGoalOfType(goal: Goal) = goal is BreakDoorGoal
}
