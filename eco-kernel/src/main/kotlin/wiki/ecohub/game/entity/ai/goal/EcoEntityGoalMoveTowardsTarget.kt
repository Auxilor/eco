package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to move towards a target.
 *
 * @property speed       The speed at which to move towards the target.
 * @property maxDistance The maximum distance the target can be where the entity will still move towards it.
 */
data class EcoEntityGoalMoveTowardsTarget(
    val speed: Double,
    val maxDistance: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:move_towards_target"
}
