package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to navigate and search for a nearby village.
 *
 * @property speed      The speed at which to move back to the village.
 * @property canDespawn If the entity can despawn.
 */
data class EcoEntityGoalMoveBackToVillage(
    val speed: Double,
    val canDespawn: Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:move_back_to_village"
}
