package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Will make the entity actively avoid the sunlight.
 *
 * @property speed The speed at which to flee.
 */
data class EcoEntityGoalFleeSun(
    val speed: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:flee_sun"
}
