package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestAttackable
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.targetSelector
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [TargetGoalNearestAttackable].
 */
object NearestAttackableGoalFactory : TargetGoalFactory<TargetGoalNearestAttackable> {
    override fun create(apiGoal: TargetGoalNearestAttackable, entity: PathfinderMob): Goal {
        return NearestAttackableTargetGoal(
            entity,
            LivingEntity::class.java,
            apiGoal.reciprocalChance,
            apiGoal.checkVisibility,
            apiGoal.checkCanNavigate,
            targetSelector { candidate ->
                val eco = candidate.asBukkitEntity()

                eco != null && apiGoal.targetFilter.test(eco) && apiGoal.targets.any { t -> t.matches(eco) }
            }
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is NearestAttackableTargetGoal<*>
}
