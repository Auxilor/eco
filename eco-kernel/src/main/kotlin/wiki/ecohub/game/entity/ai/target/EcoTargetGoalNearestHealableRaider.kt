package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Raider
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows a raider to target the nearest raider that it can heal.
 *
 * @property target          The types of entities to heal.
 * @property checkVisibility If visibility should be checked.
 * @property targetFilter    The filter for targets to match.
 */
data class EcoTargetGoalNearestHealableRaider(
    val target: (Entity) -> Boolean,
    val checkVisibility: Boolean,
    val targetFilter: (LivingEntity) -> Boolean = { true }
) : EcoTargetGoal<Raider> {
    override val key: String
        get() = "minecraft:nearest_healable_raider"
}
