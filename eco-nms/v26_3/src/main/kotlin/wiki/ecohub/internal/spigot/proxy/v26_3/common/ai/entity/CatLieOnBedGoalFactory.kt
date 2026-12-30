package wiki.ecohub.internal.spigot.proxy.v26_3.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.CatLieOnBlockGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.animal.feline.Cat
import wiki.ecohub.game.entity.ai.goal.EntityGoalCatLieOnBed
import wiki.ecohub.internal.spigot.proxy.v26_2.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalCatLieOnBed].
 */
object CatLieOnBedGoalFactory : EntityGoalFactory<EntityGoalCatLieOnBed> {
    override fun create(apiGoal: EntityGoalCatLieOnBed, entity: PathfinderMob): Goal? {
        return CatLieOnBlockGoal(
            entity as? Cat ?: return null,
            apiGoal.speed,
            apiGoal.range
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is CatLieOnBlockGoal
}
