package wiki.ecohub.internal.spigot.proxy.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.UseItemGoal
import org.bukkit.craftbukkit.CraftSound
import wiki.ecohub.game.entity.ai.goal.EntityGoalUseItem
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack

/**
 * Creates the NMS goal for [EntityGoalUseItem].
 */
object UseItemGoalFactory : EntityGoalFactory<EntityGoalUseItem> {
    /**
     * Implementation notes:
     * - `return UseItemGoal`: Not SoundEvent(key, ...): its key type became Identifier at 1.21.11, breaking every
     *   version this module is relocated into from then on.
     */
    override fun create(apiGoal: EntityGoalUseItem, entity: PathfinderMob): Goal {
        return UseItemGoal(
            entity,
            apiGoal.item.asNMSStack(),
            CraftSound.bukkitToMinecraft(apiGoal.sound),
        ) {
            it.asBukkitEntity()?.let { bukkit -> apiGoal.condition.test(bukkit) } == true
        }
    }

    override fun isGoalOfType(goal: Goal) = goal is UseItemGoal<*>
}
