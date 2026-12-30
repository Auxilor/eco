package wiki.ecohub.internal.spigot.proxy.v1_21_11.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.CatLieOnBedGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.animal.feline.Cat
import wiki.ecohub.game.entity.ai.goal.EntityGoalCatLieOnBed
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalCatLieOnBed].
 */
object CatLieOnBedGoalFactory : EntityGoalFactory<EntityGoalCatLieOnBed> {
    override fun create(apiGoal: EntityGoalCatLieOnBed, entity: PathfinderMob): Goal? {
        return CatLieOnBedGoal(
            entity as? Cat ?: return null,
            apiGoal.speed,
            apiGoal.range
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is CatLieOnBedGoal
}
