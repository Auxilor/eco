package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.NeutralMob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal
import wiki.ecohub.game.entity.ai.target.TargetGoalResetUniversalAnger
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory

/**
 * Creates the NMS goal for [TargetGoalResetUniversalAnger].
 */
object ResetUniversalAngerGoalFactory : TargetGoalFactory<TargetGoalResetUniversalAnger> {
    override fun create(apiGoal: TargetGoalResetUniversalAnger, entity: PathfinderMob): Goal? {
        if (entity !is NeutralMob) return null

        return ResetUniversalAngerTargetGoal(
            entity,
            apiGoal.triggerOthers
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is ResetUniversalAngerTargetGoal<*>
}
