package wiki.ecohub.internal.spigot.proxy.common.ai.target

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal
import wiki.ecohub.game.entity.ai.target.TargetGoalOwnerHurtBy
import wiki.ecohub.internal.spigot.proxy.common.ai.TargetGoalFactory

/**
 * Creates the NMS goal for [TargetGoalOwnerHurtBy].
 */
object OwnerHurtByGoalFactory : TargetGoalFactory<TargetGoalOwnerHurtBy> {
    override fun create(apiGoal: TargetGoalOwnerHurtBy, entity: PathfinderMob): Goal? {
        return OwnerHurtByTargetGoal(
            entity as? TamableAnimal ?: return null
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is OwnerHurtByTargetGoal
}
