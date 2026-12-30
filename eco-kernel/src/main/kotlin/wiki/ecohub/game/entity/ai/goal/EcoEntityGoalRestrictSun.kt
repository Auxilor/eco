package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to actively avoid direct sunlight.
 */
data object EcoEntityGoalRestrictSun : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:restrict_sun"
}
