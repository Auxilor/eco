package wiki.ecohub.internal.spigot.proxy.v26_1_2.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.FollowPlayerRiddenEntityGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.vehicle.boat.AbstractBoat
import wiki.ecohub.game.entity.ai.goal.EntityGoalFollowBoats
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalFollowBoats].
 */
object FollowBoatsGoalFactory : EntityGoalFactory<EntityGoalFollowBoats> {
    override fun create(apiGoal: EntityGoalFollowBoats, entity: PathfinderMob): Goal {
        return FollowPlayerRiddenEntityGoal(
            entity,
            AbstractBoat::class.java
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is FollowPlayerRiddenEntityGoal
}
