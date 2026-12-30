package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal
import wiki.ecohub.game.entity.ai.target.TargetGoalNonTameRandom
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.targetSelector
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [TargetGoalNonTameRandom].
 */
object NonTameRandomGoalFactory : TargetGoalFactory<TargetGoalNonTameRandom> {
    override fun create(apiGoal: TargetGoalNonTameRandom, entity: PathfinderMob): Goal? {
        return NonTameRandomTargetGoal(
            entity as? TamableAnimal ?: return null,
            LivingEntity::class.java,
            apiGoal.checkVisibility,
            targetSelector { candidate ->
                val eco = candidate.asBukkitEntity()

                eco != null && apiGoal.targetFilter.test(eco) && apiGoal.target.matches(eco)
            }
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is NonTameRandomTargetGoal<*>
}
