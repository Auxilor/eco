package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.InteractGoal
import net.minecraft.world.entity.player.Player
import org.bukkit.craftbukkit.CraftWorld
import wiki.ecohub.game.entity.ai.goal.EntityGoalInteract
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity

/**
 * Creates the NMS goal for [EntityGoalInteract].
 */
object InteractGoalFactory : EntityGoalFactory<EntityGoalInteract> {
    override fun create(apiGoal: EntityGoalInteract, entity: PathfinderMob): Goal {
        return EnhancedInteractGoal(
            mob = entity,
            target = apiGoal.target,
            range = apiGoal.range.toFloat(),
            chance = apiGoal.chance.toFloat(),
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is InteractGoal
}

@Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
private class EnhancedInteractGoal(
    mob: PathfinderMob,
    private val target: TestableEntity,
    range: Float,
    chance: Float
) : InteractGoal(
    mob,
    LivingEntity::class.java,
    range,
    chance
) {
    override fun canUse(): Boolean {
        return if (mob.getRandom().nextFloat() >= probability) {
            false
        } else {
            if (mob.target != null) {
                lookAt = mob.target
            }
            val level = (mob.bukkitEntity.world as CraftWorld).handle

            lookAt = if (lookAtType == Player::class.java) {
                level.getNearestPlayer(lookAtContext, mob, mob.x, mob.eyeY, mob.z)
            } else {
                level.getNearestEntity(
                    level.getEntitiesOfClass(
                        lookAtType, mob.boundingBox.inflate(
                            lookDistance.toDouble(), VERTICAL_RANGE, lookDistance.toDouble()
                        )
                    ) { target.matches(it.asBukkitEntity()) },
                    lookAtContext, mob, mob.x, mob.eyeY, mob.z
                )
            }
            lookAt != null
        }
    }

    private companion object {
        /** How far above and below the mob it looks for a target, in blocks. */
        const val VERTICAL_RANGE = 3.0
    }
}
