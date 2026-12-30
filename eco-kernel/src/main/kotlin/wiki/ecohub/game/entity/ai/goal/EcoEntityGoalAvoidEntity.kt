package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Entity
import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Avoid entities.
 *
 * @property entity    The entity type to avoid.
 * @property distance  The distance at which to start avoiding the entity.
 * @property slowSpeed The slow movement speed.
 * @property fastSpeed The fast movement speed.
 */
data class EcoEntityGoalAvoidEntity(
    val entity: (Entity) -> Boolean,
    val distance: Double,
    val slowSpeed: Double,
    val fastSpeed: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:avoid_entity"
}
