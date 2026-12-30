package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.player.Player
import wiki.ecohub.game.entity.ai.goal.EntityGoalLookAtPlayer
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalLookAtPlayer].
 */
object LookAtPlayerGoalFactory : EntityGoalFactory<EntityGoalLookAtPlayer> {
    override fun create(apiGoal: EntityGoalLookAtPlayer, entity: PathfinderMob): Goal {
        return LookAtPlayerGoal(
            entity,
            Player::class.java,
            apiGoal.range.toFloat(),
            apiGoal.chance.toFloat(),
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is LookAtPlayerGoal
}
