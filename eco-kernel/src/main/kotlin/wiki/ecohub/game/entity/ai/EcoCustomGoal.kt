package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Mob
import java.util.EnumSet

/**
 * A goal with its own behaviour, usable as either an entity or a target goal.
 *
 * Each mob it is added to gets its own instance through [initialize].
 */
abstract class EcoCustomGoal<T : Mob> : EcoEntityGoal<T>, EcoTargetGoal<T> {
    private val flags: MutableSet<GoalFlag> = EnumSet.noneOf(GoalFlag::class.java)

    /**
     * Set up this goal for a mob it has been added to.
     *
     * @param mob The mob.
     */
    abstract fun initialize(mob: T)

    /**
     * If this goal should start running.
     */
    abstract fun canUse(): Boolean

    /**
     * If this goal should keep running. Defaults to [canUse].
     *
     * @return If the goal should continue.
     */
    open fun canContinueToUse(): Boolean = canUse()

    /**
     * If a higher-priority goal can stop this one while it runs.
     */
    open fun isInterruptable(): Boolean = true

    /**
     * Called when the goal starts running.
     */
    open fun start() {
    }

    /**
     * Called every tick while the goal runs.
     */
    open fun tick() {
    }

    /**
     * Called when the goal stops running.
     */
    open fun stop() {
    }

    /**
     * The controls this goal occupies while running; goals sharing a flag cannot run together.
     */
    open fun getFlags(): Set<GoalFlag> = EnumSet.copyOf(flags)

    /**
     * Set the controls this goal occupies while running.
     *
     * @param flags The flags.
     */
    fun setFlags(vararg flags: GoalFlag) {
        setFlags(flags.toSet())
    }

    /**
     * Set the controls this goal occupies while running.
     *
     * @param flags The flags.
     */
    open fun setFlags(flags: Set<GoalFlag>) {
        this.flags.clear()
        this.flags.addAll(flags)
    }
}
