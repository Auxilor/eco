package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.NearestHealableRaiderTargetGoal
import net.minecraft.world.entity.raid.Raider
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestHealableRaider
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.targetSelector
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [TargetGoalNearestHealableRaider].
 */
object NearestHealableRaiderGoalFactory : TargetGoalFactory<TargetGoalNearestHealableRaider> {
    override fun create(apiGoal: TargetGoalNearestHealableRaider, entity: PathfinderMob): Goal? {
        return NearestHealableRaiderTargetGoal(
            entity as? Raider ?: return null,
            LivingEntity::class.java,
            apiGoal.checkVisibility,
            targetSelector { candidate ->
                val eco = candidate.asBukkitEntity()

                eco != null && apiGoal.targetFilter.test(eco) && apiGoal.target.matches(eco)
            }
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is NearestHealableRaiderTargetGoal<*>
}
