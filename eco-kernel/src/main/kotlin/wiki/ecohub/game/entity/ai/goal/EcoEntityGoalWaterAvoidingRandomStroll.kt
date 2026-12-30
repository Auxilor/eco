package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Stroll randomly while avoiding water.
 *
 * @property speed  The speed.
 * @property chance The chance to stroll every tick, between 0 and 1.
 */
data class EcoEntityGoalWaterAvoidingRandomStroll(
    val speed: Double,
    val chance: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:water_avoiding_random_stroll"
}
