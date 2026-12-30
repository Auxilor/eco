package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Breathe air.
 */
data object EcoEntityGoalBreatheAir : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:breathe_air"
}
