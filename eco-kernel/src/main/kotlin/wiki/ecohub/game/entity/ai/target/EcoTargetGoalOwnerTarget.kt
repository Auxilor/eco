package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Tameable
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows a tameable entity to target whatever its owner hurt.
 */
data object EcoTargetGoalOwnerTarget : EcoTargetGoal<Tameable> {
    override val key: String
        get() = "minecraft:owner_target"
}
