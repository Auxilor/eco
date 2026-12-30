package wiki.ecohub.internal.spigot.proxy.v26_4.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RangedAttackGoal
import net.minecraft.world.entity.monster.RangedAttackMob
import wiki.ecohub.game.entity.ai.goal.EntityGoalRangedAttack
import wiki.ecohub.internal.spigot.proxy.v26_3.common.ai.EntityGoalFactory

/**
 * Same as the common implementation, except 26.4 takes the attack intervals as suppliers.
 */
object RangedAttackGoalFactory : EntityGoalFactory<EntityGoalRangedAttack> {
    override fun create(apiGoal: EntityGoalRangedAttack, entity: PathfinderMob): Goal? {
        return RangedAttackGoal(
            entity as? RangedAttackMob ?: return null,
            apiGoal.speed,
            { apiGoal.minInterval },
            { apiGoal.maxInterval },
            apiGoal.maxRange.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RangedAttackGoal
}
