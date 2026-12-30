package wiki.ecohub.game.entity

import com.destroystokyo.paper.entity.ai.Goal
import com.destroystokyo.paper.entity.ai.GoalKey
import com.destroystokyo.paper.entity.ai.GoalType
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import org.bukkit.entity.Phantom
import org.bukkit.entity.Slime
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.ai.EcoCustomGoal
import wiki.ecohub.game.entity.ai.EcoEntityGoal
import wiki.ecohub.game.entity.ai.EcoGoal
import wiki.ecohub.game.entity.ai.EcoTargetGoal
import java.util.EnumSet

/**
 * Add [goal]; lower [priority] runs first.
 */
fun Mob.addEntityGoal(priority: Int, goal: EcoEntityGoal<*>) {
    addEcoGoal(priority, goal)
}

/**
 * Remove [goal]. Has no effect off Paper.
 *
 * @param goal The goal.
 */
fun Mob.removeEntityGoal(goal: EcoEntityGoal<*>) {
    removeEcoGoal(goal)
}

/**
 * Implementation notes:
 * - `if (Platform.current.isPaper)`: GoalType is Paper-only, so it must not be touched before the platform check
 */
fun Mob.clearEntityGoals() {
    if (Platform.current.isPaper) {
        clearEcoGoals(GoalType.MOVE, GoalType.LOOK, GoalType.JUMP, GoalType.UNKNOWN_BEHAVIOR)
    }
}

/**
 * Add [goal]; lower [priority] runs first.
 */
fun Mob.addTargetGoal(priority: Int, goal: EcoTargetGoal<*>) {
    addEcoGoal(priority, goal)
}

/**
 * Remove [goal]. Has no effect off Paper.
 *
 * @param goal The goal.
 */
fun Mob.removeTargetGoal(goal: EcoTargetGoal<*>) {
    removeEcoGoal(goal)
}

/**
 * Remove every target goal. Has no effect off Paper.
 */
fun Mob.clearTargetGoals() {
    if (Platform.current.isPaper) {
        clearEcoGoals(GoalType.TARGET)
    }
}

// Paper can only add goals with their own behaviour; vanilla goals cannot be built through its API
private fun Mob.addEcoGoal(priority: Int, goal: EcoGoal<*>) {
    if (!Platform.current.isPaper || goal !is EcoCustomGoal<*>) {
        return
    }

    @Suppress("UNCHECKED_CAST")
    val custom = goal as EcoCustomGoal<Mob>
    custom.initialize(this)

    val key = ecoGoalKey(goal) ?: return
    Bukkit.getMobGoals().addGoal(this, priority, object : Goal<Mob> {
        override fun shouldActivate(): Boolean = custom.canUse()

        override fun shouldStayActive(): Boolean = custom.canContinueToUse()

        override fun start() = custom.start()

        override fun stop() = custom.stop()

        override fun tick() = custom.tick()

        override fun getKey(): GoalKey<Mob> = key

        override fun getTypes(): EnumSet<GoalType> =
            custom.getFlags().mapTo(EnumSet.noneOf(GoalType::class.java)) { GoalType.valueOf(it.name) }
    })
}

private fun Mob.removeEcoGoal(goal: EcoGoal<*>) {
    if (!Platform.current.isPaper) {
        return
    }
    Bukkit.getMobGoals().removeGoal(this, ecoGoalKey(goal) ?: return)
}

private fun Mob.clearEcoGoals(vararg types: GoalType) {
    if (!Platform.current.isPaper) {
        return
    }
    types.forEach { Bukkit.getMobGoals().removeAllGoals(this, it) }
}

/**
 * The size of this slime, magma cube or phantom, or null for mobs that do not come in sizes.
 *
 * Slimes and phantoms share no sized interface in the Bukkit API. Setting null, or setting
 * the size of a mob that has none, is ignored.
 */
var Mob.mobSize: Int?
    get() = when (this) {
        is Slime -> size
        is Phantom -> size
        else -> null
    }
    set(size) {
        if (size == null) {
            return
        }
        when (this) {
            is Slime -> this.size = size
            is Phantom -> this.size = size
        }
    }

// The Spigot API has no access to mob goals, so goals are ignored there.
// Goals for a type of mob this is not, such as a cat goal on a zombie, have no effect.

// Keyed on the runtime entity class, so adding and removing a goal on the same mob agree
@Suppress("UNCHECKED_CAST")
private fun Mob.ecoGoalKey(goal: EcoGoal<*>): GoalKey<Mob>? {
    val key = NamespacedKey.fromString(goal.key) ?: return null
    return GoalKey.of(javaClass as Class<Mob>, key)
}
