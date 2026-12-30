package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Entity
import org.bukkit.entity.Mob
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows an entity to target whatever hurt it.
 *
 * @property blacklist The entities not to target when hurt by them.
 */
data class EcoTargetGoalHurtBy(
    val blacklist: (Entity) -> Boolean
) : EcoTargetGoal<Mob> {
    override val key: String
        get() = "minecraft:hurt_by"
}
