package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Tameable
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows a tameable entity to target a random matching entity, as long as it is not tamed.
 *
 * @property target          The types of entities to heal.
 * @property checkVisibility If visibility should be checked.
 * @property targetFilter    The filter for targets to match.
 */
data class EcoTargetGoalNonTameRandom(
    val target: (Entity) -> Boolean,
    val checkVisibility: Boolean,
    val targetFilter: (LivingEntity) -> Boolean = { true }
) : EcoTargetGoal<Tameable> {
    override val key: String
        get() = "minecraft:non_tame_random"
}
