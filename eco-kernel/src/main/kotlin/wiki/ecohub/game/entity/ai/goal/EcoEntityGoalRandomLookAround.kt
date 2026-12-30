package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to choose a random direction to look in for a random duration within a range.
 */
data object EcoEntityGoalRandomLookAround : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:random_look_around"
}
