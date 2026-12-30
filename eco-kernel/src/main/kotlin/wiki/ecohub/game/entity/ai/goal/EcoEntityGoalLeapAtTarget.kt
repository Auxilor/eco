package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to jump towards a target.
 *
 * @property velocity The leap velocity.
 */
data class EcoEntityGoalLeapAtTarget(
    val velocity: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:leap_at_target"
}
