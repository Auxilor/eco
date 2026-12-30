package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Mob
import java.util.EnumSet

/**
 * Base class for all custom goals.
 *
 * Can be used both for entity goals and target goals.
 *
 * @param T The type of mob that this goal can be applied to.
 */
abstract class CustomGoal<T : Mob> protected constructor() : EntityGoal<T>, TargetGoal<T> {
    /**
     * The flags for the goal.
     */
    private val flags: MutableSet<GoalFlag> = EnumSet.noneOf(GoalFlag::class.java)

    /**
     * Initialize the goal with a mob.
     *
     * This will be run before any implementation code, treat this as the constructor.
     *
     * @param mob The mob.
     */
    abstract fun initialize(mob: T)

    /**
     * Get if the goal can be used.
     *
     * The goal will be started if this returns true.
     *
     * @return If the goal can be used.
     */
    abstract fun canUse(): Boolean

    /**
     * Tick the goal.
     *
     * Runs every tick as long as [canContinueToUse] returns true.
     *
     * Runs after [start].
     */
    open fun tick() {
    }

    /**
     * Start the goal.
     *
     * Runs once [canUse] returns true.
     */
    open fun start() {
    }

    /**
     * Stop the goal.
     *
     * Runs once [canContinueToUse] returns false.
     */
    open fun stop() {
    }

    /**
     * Get if the goal can continue to be used.
     *
     * Defaults to [canUse].
     *
     * @return If the goal can continue to be used.
     */
    open fun canContinueToUse(): Boolean = this.canUse()

    /**
     * Get if the goal is interruptable.
     *
     * @return If interruptable.
     */
    open fun isInterruptable(): Boolean = true

    /**
     * Get the goal flags.
     *
     * @return A copy of the flags.
     */
    open fun getFlags(): EnumSet<GoalFlag> = EnumSet.copyOf(this.flags)

    /**
     * Set the flags for the goal.
     *
     * @param flags The flags.
     */
    fun setFlags(vararg flags: GoalFlag) {
        this.setFlags(EnumSet.copyOf(flags.toList()))
    }

    /**
     * Set the flags for the goal.
     *
     * @param flags The flags.
     */
    open fun setFlags(flags: EnumSet<GoalFlag>) {
        this.flags.clear()
        this.flags.addAll(flags)
    }

    override fun addToEntity(
        entity: T,
        priority: Int
    ): T {
        throw UnsupportedOperationException(
            "Shorthand syntax is not supported for custom goals by default as they can be both entity and target goals."
        )
    }
}
