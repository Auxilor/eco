package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import wiki.ecohub.game.entity.ai.target.TargetGoalHurtBy
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [TargetGoalHurtBy].
 */
object HurtByGoalFactory : TargetGoalFactory<TargetGoalHurtBy> {
    override fun create(apiGoal: TargetGoalHurtBy, entity: PathfinderMob): Goal {
        return EnhancedHurtByTargetGoal(
            entity,
            apiGoal.blacklist
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is HurtByTargetGoal
}

private class EnhancedHurtByTargetGoal(
    mob: PathfinderMob,
    private val blacklist: TestableEntity
) : HurtByTargetGoal(
    mob
) {
    override fun canAttack(target: LivingEntity?, targetPredicate: TargetingConditions): Boolean {
        if (blacklist.matches(target?.asBukkitEntity())) {
            return false
        }

        return super.canAttack(target, targetPredicate)
    }
}
