package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows entities to make close combat melee attacks.
 *
 * @property speed            The speed at which to attack the target.
 * @property pauseWhenMobIdle If the entity should pause attacking when the target is idle.
 */
data class EcoEntityGoalMeleeAttack(
    val speed: Double,
    val pauseWhenMobIdle: Boolean
) : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:melee_attack"
}
