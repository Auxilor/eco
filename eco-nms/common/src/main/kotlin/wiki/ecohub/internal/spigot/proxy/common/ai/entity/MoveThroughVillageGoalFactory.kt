package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveThroughVillage
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalMoveThroughVillage].
 */
object MoveThroughVillageGoalFactory : EntityGoalFactory<EntityGoalMoveThroughVillage> {
    override fun create(apiGoal: EntityGoalMoveThroughVillage, entity: PathfinderMob): Goal {
        return MoveThroughVillageGoal(
            entity,
            apiGoal.speed,
            apiGoal.onlyAtNight,
            apiGoal.distance
        ) { apiGoal.canPassThroughDoors }
    }

    override fun isGoalOfType(goal: Goal) = goal is MoveThroughVillageGoal
}
