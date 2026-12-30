package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to follow and gather around all types of mobs, both hostile and neutral mobs.
 *
 * @property speed       The speed at which to follow.
 * @property minDistance The minimum follow distance.
 * @property maxDistance The maximum follow distance.
 */
data class EcoEntityGoalFollowMobs(
    val speed: Double,
    val minDistance: Double,
    val maxDistance: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:follow_mobs"
}
