package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.goal.EntityGoalAvoidEntity
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [EntityGoalAvoidEntity].
 */
object AvoidEntityGoalFactory : EntityGoalFactory<EntityGoalAvoidEntity> {
    override fun create(apiGoal: EntityGoalAvoidEntity, entity: PathfinderMob): Goal {
        return AvoidEntityGoal(
            entity,
            LivingEntity::class.java,
            apiGoal.distance.toFloat(),
            apiGoal.slowSpeed,
            apiGoal.fastSpeed
        ) { apiGoal.entity.matches(it.asBukkitEntity()) }
    }

    override fun isGoalOfType(goal: Goal) = goal is AvoidEntityGoal<*>
}
