package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Fly randomly while avoiding water.
 *
 * @property speed The speed.
 */
data class EcoEntityGoalWaterAvoidingRandomFlying(
    val speed: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:water_avoiding_random_flying"
}
