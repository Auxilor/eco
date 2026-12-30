package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalMeleeAttack
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalMeleeAttack].
 */
object MeleeAttackGoalFactory : EntityGoalFactory<EntityGoalMeleeAttack> {
    override fun create(apiGoal: EntityGoalMeleeAttack, entity: PathfinderMob): Goal {
        return MeleeAttackGoal(
            entity,
            apiGoal.speed,
            apiGoal.pauseWhenMobIdle
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is MeleeAttackGoal
}
