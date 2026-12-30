package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Attack like an ocelot.
 */
data object EcoEntityGoalOcelotAttack : EcoEntityGoal<Mob> {
    override val key: String
        get() = "minecraft:ocelot_attack"
}
