package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to break down doors.
 *
 * @property ticks The time taken to break the door. Minimum value is 240, as set by the game.
 */
data class EcoEntityGoalBreakDoors(
    val ticks: Int
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:break_doors"
}
