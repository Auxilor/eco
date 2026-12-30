package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Wolf
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows a wolf to beg.
 *
 * @property distance The distance at which to beg from.
 */
data class EcoEntityGoalWolfBeg(
    val distance: Double
) : EcoEntityGoal<Wolf> {
    override val key: String
        get() = "minecraft:wolf_beg"
}
