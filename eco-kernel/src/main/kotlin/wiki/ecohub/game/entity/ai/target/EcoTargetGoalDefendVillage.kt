package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.IronGolem
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows an iron golem to defend a village by targeting entities that have attacked its villagers.
 */
data object EcoTargetGoalDefendVillage : EcoTargetGoal<IronGolem> {
    override val key: String
        get() = "minecraft:defend_village"
}
