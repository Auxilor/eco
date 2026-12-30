package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Ranged attack.
 *
 * Only supports mobs that have ranged attacks.
 *
 * @property speed       The speed.
 * @property minInterval The minimum interval between attacks (in ticks).
 * @property maxInterval The maximum interval between attacks (in ticks).
 * @property maxRange    The max range at which to attack.
 */
data class EcoEntityGoalRangedAttack(
    val speed: Double,
    val minInterval: Int,
    val maxInterval: Int,
    val maxRange: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:ranged_attack"
}
