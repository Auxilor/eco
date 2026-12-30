package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to react when it receives damage.
 *
 * @property speed The speed at which to panic.
 */
data class EcoEntityGoalPanic(
    val speed: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:panic"
}
