package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Tameable
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows a tameable entity to target whatever hurt its owner.
 */
data object EcoTargetGoalOwnerHurtBy : EcoTargetGoal<Tameable> {
    override val key: String
        get() = "minecraft:owner_hurt_by"
}
