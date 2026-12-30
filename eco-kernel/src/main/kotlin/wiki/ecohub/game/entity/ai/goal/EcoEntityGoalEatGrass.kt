package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to eat the ground.
 */
data object EcoEntityGoalEatGrass : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:eat_grass"
}
