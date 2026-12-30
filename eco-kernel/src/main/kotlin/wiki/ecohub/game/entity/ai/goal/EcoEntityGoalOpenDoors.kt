package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to interact and open a door.
 *
 * @property delayClosing If closing the door should be delayed.
 */
data class EcoEntityGoalOpenDoors(
    val delayClosing: Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:open_doors"
}
