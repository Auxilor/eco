package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Entity
import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Interact with other mobs.
 *
 * @property target The type of entity to interact with.
 * @property range  The range at which to interact.
 * @property chance The chance for interaction, between 0 and 1.
 */
data class EcoEntityGoalInteract(
    val target: (Entity) -> Boolean,
    val range: Double,
    val chance: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:interact"
}
