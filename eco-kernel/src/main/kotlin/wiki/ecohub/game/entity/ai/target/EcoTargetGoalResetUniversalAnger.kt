package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Resets the entity's universal anger, making it forget its current target.
 *
 * Can only be applied to neutral mobs.
 *
 * @property triggerOthers If nearby mobs of the same type should have their anger reset too.
 */
data class EcoTargetGoalResetUniversalAnger(
    val triggerOthers: Boolean
) : EcoTargetGoal<Mob> {
    override val key: String
        get() = "minecraft:reset_universal_anger"
}
