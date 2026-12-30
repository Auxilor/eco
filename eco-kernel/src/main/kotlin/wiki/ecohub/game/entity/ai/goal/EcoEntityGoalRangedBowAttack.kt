package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Monster
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Ranged attack.
 *
 * Only supports monsters that have bow attacks.
 *
 * @property speed    The speed.
 * @property interval The interval between attacks (in ticks).
 * @property range    The max range at which to attack.
 */
data class EcoEntityGoalRangedBowAttack(
    val speed: Double,
    val interval: Int,
    val range: Double
) : EcoEntityGoal<Monster> {
    override val key: String
        get() = "minecraft:ranged_bow_attack"
}
