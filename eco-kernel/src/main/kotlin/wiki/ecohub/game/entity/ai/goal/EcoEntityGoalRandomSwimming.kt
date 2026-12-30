package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to swim in a random point in water.
 *
 * @property speed    The speed at which to move around.
 * @property interval The amount of ticks to wait (on average) between swimming around.
 */
data class EcoEntityGoalRandomSwimming(
    val speed: Double,
    val interval: Int
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:random_swimming"
}
