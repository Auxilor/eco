package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Move towards restriction.
 *
 * @property speed The speed at which to move towards the restriction.
 */
data class EcoEntityGoalMoveTowardsRestriction(
    val speed: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:move_towards_restriction"
}
