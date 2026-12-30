package wiki.ecohub.internal.spigot.proxy.common.ai

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.CustomGoal
import wiki.ecohub.game.entity.ai.GoalFlag
import wiki.ecohub.internal.spigot.proxy.common.asBukkitEntity
import java.util.EnumSet

private class NMSCustomGoal<T : Mob>(
    val customEntityGoal: CustomGoal<T>,
    entity: PathfinderMob
) : Goal() {
    init {
        @Suppress("UNCHECKED_CAST")
        customEntityGoal.initialize(checkNotNull(entity.asBukkitEntity()) as T)
        this.setFlags(EnumSet.copyOf(toNMSFlags(customEntityGoal.getFlags())))
    }

    override fun canUse(): Boolean = customEntityGoal.canUse()

    override fun tick() {
        customEntityGoal.tick()
    }

    override fun start() {
        customEntityGoal.start()
    }

    override fun stop() {
        customEntityGoal.stop()
    }

    override fun canContinueToUse(): Boolean = customEntityGoal.canContinueToUse()

    override fun isInterruptable(): Boolean = customEntityGoal.isInterruptable()

    override fun setFlags(controls: EnumSet<Flag>) {
        super.setFlags(controls)
        customEntityGoal.setFlags(EnumSet.copyOf(toEcoFlags(controls)))
    }

    private fun toEcoFlags(flags: Collection<Goal.Flag>): Collection<GoalFlag> =
        GoalFlag.entries.filter { toNMSFlag(it) in flags }

    private fun toNMSFlags(flags: Collection<GoalFlag>): Collection<Goal.Flag> = flags.map(::toNMSFlag)

    private fun toNMSFlag(flag: GoalFlag): Goal.Flag = when (flag) {
        GoalFlag.JUMP -> Goal.Flag.JUMP
        GoalFlag.LOOK -> Goal.Flag.LOOK
        GoalFlag.MOVE -> Goal.Flag.MOVE
        GoalFlag.TARGET -> Goal.Flag.TARGET
    }
}

/**
 * Creates NMS goals that delegate to a [CustomGoal].
 *
 * Serves as both an entity goal factory and a target goal factory.
 */
object CustomGoalFactory : EntityGoalFactory<CustomGoal<*>>, TargetGoalFactory<CustomGoal<*>> {
    override fun create(apiGoal: CustomGoal<*>, entity: PathfinderMob): Goal {
        @Suppress("UNCHECKED_CAST")
        return NMSCustomGoal(apiGoal as CustomGoal<Mob>, entity)
    }

    override fun isGoalOfType(goal: Goal): Boolean = goal is NMSCustomGoal<*>

    /**
     * Check if an NMS goal wraps a custom goal of the same class as another.
     *
     * @param goal The NMS goal.
     * @param apiGoal The custom goal to compare against.
     * @return If the goal wraps a custom goal of the same class.
     */
    fun isGoalOfType(goal: Goal, apiGoal: CustomGoal<*>): Boolean {
        if (goal !is NMSCustomGoal<*>) return false

        return goal.customEntityGoal::class.java.name == apiGoal::class.java.name
    }
}
