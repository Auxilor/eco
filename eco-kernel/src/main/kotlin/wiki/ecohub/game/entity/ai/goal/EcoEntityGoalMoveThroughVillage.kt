package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows the entity to create paths around the village.
 *
 * @property speed               The speed at which to move through the village.
 * @property onlyAtNight         If the entity can only move through village at night.
 * @property distance            The distance to move through the village.
 * @property canPassThroughDoors If the entity can pass through doors.
 */
data class EcoEntityGoalMoveThroughVillage(
    val speed: Double,
    val onlyAtNight: Boolean,
    val distance: Int,
    val canPassThroughDoors: Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:move_through_village"
}
