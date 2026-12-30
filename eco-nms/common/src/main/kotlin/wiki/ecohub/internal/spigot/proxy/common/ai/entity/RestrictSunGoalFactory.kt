package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RestrictSunGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalRestrictSun
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalRestrictSun].
 */
object RestrictSunGoalFactory : EntityGoalFactory<EntityGoalRestrictSun> {
    override fun create(apiGoal: EntityGoalRestrictSun, entity: PathfinderMob): Goal {
        return RestrictSunGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RestrictSunGoal
}
