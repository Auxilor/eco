package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an entity to look at the player by rotating the head bone pose within a set limit.
 *
 * @property range  The range at which to look at the player.
 * @property chance The chance to look at the player, between 0 and 1.
 */
data class EcoEntityGoalLookAtPlayer(
    val range: Double,
    val chance: Double
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:look_at_player"
}
