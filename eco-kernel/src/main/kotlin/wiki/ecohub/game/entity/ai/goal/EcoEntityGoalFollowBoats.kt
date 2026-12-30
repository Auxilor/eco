package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Follow boats.
 */
data object EcoEntityGoalFollowBoats : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:follow_boats"
}
