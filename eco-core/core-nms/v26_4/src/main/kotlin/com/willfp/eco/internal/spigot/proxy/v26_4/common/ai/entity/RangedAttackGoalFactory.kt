package com.willfp.eco.internal.spigot.proxy.v26_4.common.ai.entity

import com.willfp.eco.core.entities.ai.entity.EntityGoalRangedAttack
import com.willfp.eco.internal.spigot.proxy.v26_3.common.ai.EntityGoalFactory
import java.util.function.IntSupplier
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RangedAttackGoal
import net.minecraft.world.entity.monster.RangedAttackMob

/**
 * Same as the common implementation, except 26.4 takes the attack intervals as [IntSupplier]s.
 */
object RangedAttackGoalFactory : EntityGoalFactory<EntityGoalRangedAttack> {
    override fun create(apiGoal: EntityGoalRangedAttack, entity: PathfinderMob): Goal? {
        return RangedAttackGoal(
            entity as? RangedAttackMob ?: return null,
            apiGoal.speed,
            IntSupplier { apiGoal.minInterval },
            IntSupplier { apiGoal.maxInterval },
            apiGoal.maxRange.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RangedAttackGoal
}
