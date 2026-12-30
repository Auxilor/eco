package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to float on water.
 */
data object EcoEntityGoalFloat : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:float"
}
