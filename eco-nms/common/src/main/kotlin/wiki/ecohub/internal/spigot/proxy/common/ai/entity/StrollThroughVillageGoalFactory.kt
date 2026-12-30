package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalStrollThroughVillage
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalStrollThroughVillage].
 */
object StrollThroughVillageGoalFactory : EntityGoalFactory<EntityGoalStrollThroughVillage> {
    override fun create(apiGoal: EntityGoalStrollThroughVillage, entity: PathfinderMob): Goal {
        return StrollThroughVillageGoal(
            entity,
            apiGoal.searchRange
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is StrollThroughVillageGoal
}
