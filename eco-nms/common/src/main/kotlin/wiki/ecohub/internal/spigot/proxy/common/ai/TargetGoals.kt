package wiki.ecohub.internal.spigot.proxy.common.ai

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.CustomGoal
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.target.TargetGoalHurtBy
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestAttackable
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestAttackableWitch
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestHealableRaider
import wiki.ecohub.game.entity.ai.target.TargetGoalNonTameRandom
import wiki.ecohub.game.entity.ai.target.TargetGoalOwnerHurtBy
import wiki.ecohub.game.entity.ai.target.TargetGoalOwnerTarget
import wiki.ecohub.internal.spigot.proxy.common.ai.target.HurtByGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.target.NearestAttackableGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.target.NearestAttackableWitchGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.target.NearestHealableRaiderGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.target.NonTameRandomGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.target.OwnerHurtByGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.target.OwnerTargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.getVersionedEntityGoalFactory

/**
 * Get the factory that creates the NMS goal for this target goal.
 *
 * Version-specific factories take priority over the common ones.
 *
 * @return The factory, or null if the goal is not supported.
 */
fun <T : TargetGoal<*>> T.getGoalFactory(): TargetGoalFactory<T>? {
    val versionSpecific = this.getVersionedEntityGoalFactory()
    if (versionSpecific != null) {
        return versionSpecific
    }

    @Suppress("UNCHECKED_CAST")
    return when (this) {
        is TargetGoalHurtBy -> HurtByGoalFactory
        is TargetGoalNearestAttackable -> NearestAttackableGoalFactory
        is TargetGoalNearestAttackableWitch -> NearestAttackableWitchGoalFactory
        is TargetGoalNearestHealableRaider -> NearestHealableRaiderGoalFactory
        is TargetGoalNonTameRandom -> NonTameRandomGoalFactory
        is TargetGoalOwnerHurtBy -> OwnerHurtByGoalFactory
        is TargetGoalOwnerTarget -> OwnerTargetGoalFactory
        is CustomGoal<*> -> CustomGoalFactory
        else -> null
    } as TargetGoalFactory<T>?
}

/**
 * Creates NMS goals from eco target goals.
 *
 * @param T The target goal type.
 */
interface TargetGoalFactory<T : TargetGoal<*>> {
    /**
     * Create the NMS goal.
     *
     * @param apiGoal The eco goal.
     * @param entity The entity the goal is for.
     * @return The NMS goal, or null if it cannot be created for this entity.
     */
    fun create(apiGoal: T, entity: PathfinderMob): Goal?
    /**
     * Check if an NMS goal is of the type this factory creates.
     *
     * @param goal The NMS goal.
     * @return If the goal is of this factory's type.
     */
    fun isGoalOfType(goal: Goal): Boolean
}
