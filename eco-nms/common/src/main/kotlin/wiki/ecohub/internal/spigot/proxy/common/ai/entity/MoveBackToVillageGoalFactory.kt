package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.MoveBackToVillageGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveBackToVillage
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalMoveBackToVillage].
 */
object MoveBackToVillageGoalFactory : EntityGoalFactory<EntityGoalMoveBackToVillage> {
    override fun create(apiGoal: EntityGoalMoveBackToVillage, entity: PathfinderMob): Goal {
        return MoveBackToVillageGoal(
            entity,
            apiGoal.speed,
            apiGoal.canDespawn
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is MoveBackToVillageGoal
}
