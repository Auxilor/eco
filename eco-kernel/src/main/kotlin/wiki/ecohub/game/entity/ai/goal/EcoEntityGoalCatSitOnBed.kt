package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Cat
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows a cat to sit on a block, such as a bed, a chest, or a lit furnace.
 *
 * @property speed The speed at which to move to the block.
 */
data class EcoEntityGoalCatSitOnBed(
    val speed: Double
) : EcoEntityGoal<Cat> {
    override val key: String
        get() = "minecraft:cat_sit_on_bed"
}
