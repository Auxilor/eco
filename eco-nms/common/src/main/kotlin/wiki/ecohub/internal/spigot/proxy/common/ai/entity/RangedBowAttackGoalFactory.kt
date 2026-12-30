package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.RangedAttackMob
import wiki.ecohub.game.entity.ai.goal.EntityGoalRangedBowAttack
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalRangedBowAttack].
 */
object RangedBowAttackGoalFactory : EntityGoalFactory<EntityGoalRangedBowAttack> {
    override fun create(apiGoal: EntityGoalRangedBowAttack, entity: PathfinderMob): Goal? {
        if (entity !is Monster) return null
        if (entity !is RangedAttackMob) return null

        return RangedBowAttackGoal(
            entity,
            apiGoal.speed,
            apiGoal.interval,
            apiGoal.range.toFloat()
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is RangedBowAttackGoal<*>
}
