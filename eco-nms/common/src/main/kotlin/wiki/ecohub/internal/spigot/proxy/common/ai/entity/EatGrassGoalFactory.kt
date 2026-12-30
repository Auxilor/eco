package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.EatBlockGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalEatGrass
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalEatGrass].
 */
object EatGrassGoalFactory : EntityGoalFactory<EntityGoalEatGrass> {
    override fun create(apiGoal: EntityGoalEatGrass, entity: PathfinderMob): Goal {
        return EatBlockGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is EatBlockGoal
}
