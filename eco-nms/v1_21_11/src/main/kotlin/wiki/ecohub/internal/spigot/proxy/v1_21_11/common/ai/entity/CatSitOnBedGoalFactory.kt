package wiki.ecohub.internal.spigot.proxy.v1_21_11.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.animal.feline.Cat
import wiki.ecohub.game.entity.ai.goal.EntityGoalCatSitOnBed
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalCatSitOnBed].
 */
object CatSitOnBedGoalFactory : EntityGoalFactory<EntityGoalCatSitOnBed> {
    override fun create(apiGoal: EntityGoalCatSitOnBed, entity: PathfinderMob): Goal? {
        return CatSitOnBlockGoal(
            entity as? Cat ?: return null,
            apiGoal.speed
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is CatSitOnBlockGoal
}
