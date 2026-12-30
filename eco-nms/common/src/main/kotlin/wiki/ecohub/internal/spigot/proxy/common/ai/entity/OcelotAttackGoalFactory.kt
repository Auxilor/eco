package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal
import wiki.ecohub.game.entity.ai.goal.EntityGoalOcelotAttack
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalOcelotAttack].
 */
object OcelotAttackGoalFactory : EntityGoalFactory<EntityGoalOcelotAttack> {
    override fun create(apiGoal: EntityGoalOcelotAttack, entity: PathfinderMob): Goal {
        return OcelotAttackGoal(
            entity
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is OcelotAttackGoal
}
