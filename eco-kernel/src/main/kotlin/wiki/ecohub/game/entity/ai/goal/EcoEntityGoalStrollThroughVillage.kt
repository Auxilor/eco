package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows the entity to create paths around the village.
 *
 * @property searchRange The search range.
 */
data class EcoEntityGoalStrollThroughVillage(
    val searchRange: Int
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:stroll_through_village"
}
