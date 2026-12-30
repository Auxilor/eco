package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to choose a random direction to walk towards.
 *
 * @property speed      The speed at which to move around.
 * @property interval   The amount of ticks to wait (on average) between strolling around.
 * @property canDespawn If the entity can despawn.
 */
data class EcoEntityGoalRandomStroll(
    val speed: Double,
    val interval: Int,
    val canDespawn: Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:random_stroll"
}
