package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.OpenDoorGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalOpenDoors
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalOpenDoors].
 */
object OpenDoorsGoalFactory : EntityGoalFactory<EntityGoalOpenDoors> {
    override fun create(apiGoal: EntityGoalOpenDoors, entity: PathfinderMob): Goal {
        return OpenDoorGoal(
            entity,
            apiGoal.delayClosing
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is OpenDoorGoal
}
