package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.BegGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.animal.wolf.Wolf
import wiki.ecohub.game.entity.ai.goal.EntityGoalWolfBeg
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalWolfBeg].
 */
object WolfBegGoalFactory : EntityGoalFactory<EntityGoalWolfBeg> {
    override fun create(apiGoal: EntityGoalWolfBeg, entity: PathfinderMob): Goal? {
        return BegGoal(
            entity as? Wolf ?: return null,
            apiGoal.distance.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is BegGoal
}
