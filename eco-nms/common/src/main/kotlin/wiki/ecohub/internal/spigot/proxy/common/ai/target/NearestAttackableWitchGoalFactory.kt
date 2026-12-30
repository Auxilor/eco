package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableWitchTargetGoal
import net.minecraft.world.entity.raid.Raider
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestAttackableWitch
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.targetSelector
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [TargetGoalNearestAttackableWitch].
 */
object NearestAttackableWitchGoalFactory : TargetGoalFactory<TargetGoalNearestAttackableWitch> {
    override fun create(apiGoal: TargetGoalNearestAttackableWitch, entity: PathfinderMob): Goal? {
        return NearestAttackableWitchTargetGoal(
            entity as? Raider ?: return null,
            LivingEntity::class.java,
            apiGoal.reciprocalChance,
            apiGoal.checkVisibility,
            apiGoal.checkCanNavigate,
            targetSelector { candidate ->
                val eco = candidate.asBukkitEntity()

                eco != null && apiGoal.targetFilter.test(eco) && apiGoal.target.matches(eco)
            }
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is NearestAttackableTargetGoal<*>
}
