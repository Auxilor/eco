package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Cat
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows a cat to lie on a bed.
 *
 * @property speed The speed at which to move to the bed.
 * @property range The range at which to search for beds.
 */
data class EcoEntityGoalCatLieOnBed(
    val speed: Double,
    val range: Int
) : EcoEntityGoal<Cat> {
    override val key: String
        get() = "minecraft:cat_lie_on_bed"
}
