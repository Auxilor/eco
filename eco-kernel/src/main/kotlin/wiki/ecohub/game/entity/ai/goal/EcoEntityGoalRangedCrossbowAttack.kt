package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Monster
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Ranged attack.
 *
 * Only supports monsters that have crossbow attacks.
 *
 * @property speed The speed.
 * @property range The max range at which to attack.
 */
data class EcoEntityGoalRangedCrossbowAttack(
    val speed: Double,
    val range: Double
) : EcoEntityGoal<Monster> {
    override val key: String
        get() = "minecraft:ranged_crossbow_attack"
}
