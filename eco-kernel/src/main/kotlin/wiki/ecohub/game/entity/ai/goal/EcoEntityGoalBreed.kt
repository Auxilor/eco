package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Animals
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows animals to breed.
 *
 * @property speed The speed at which to move to a partner.
 */
data class EcoEntityGoalBreed(
    val speed: Double
) : EcoEntityGoal<Animals> {
    override val key: String
        get() = "minecraft:breed"
}
