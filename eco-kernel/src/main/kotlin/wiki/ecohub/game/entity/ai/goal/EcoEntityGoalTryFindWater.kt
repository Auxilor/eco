package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to move to water when on land.
 */
data object EcoEntityGoalTryFindWater : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:try_find_water"
}
