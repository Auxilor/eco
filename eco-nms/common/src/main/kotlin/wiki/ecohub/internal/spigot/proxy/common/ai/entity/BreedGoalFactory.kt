package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.BreedGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.animal.Animal
import wiki.ecohub.game.entity.ai.goal.EntityGoalBreed
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalBreed].
 */
object BreedGoalFactory : EntityGoalFactory<EntityGoalBreed> {
    override fun create(apiGoal: EntityGoalBreed, entity: PathfinderMob): Goal? {
        return BreedGoal(
            entity as? Animal ?: return null,
            apiGoal.speed
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is BreedGoal
}
