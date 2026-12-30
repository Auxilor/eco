package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal
import wiki.ecohub.game.entity.ai.target.TargetGoalOwnerTarget
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory

/**
 * Creates the NMS goal for [TargetGoalOwnerTarget].
 */
object OwnerTargetGoalFactory : TargetGoalFactory<TargetGoalOwnerTarget> {
    override fun create(apiGoal: TargetGoalOwnerTarget, entity: PathfinderMob): Goal? {
        return OwnerHurtTargetGoal(
            entity as? TamableAnimal ?: return null
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is OwnerHurtTargetGoal
}
