package wiki.ecohub.game.entity.ai.target

import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Raider
import wiki.ecohub.game.entity.ai.EcoTargetGoal

/**
 * Allows an entity to attack the closest target within a given subset of specific target types.
 *
 * @property targets          The type of entities to attack.
 * @property checkVisibility  If visibility should be checked.
 * @property checkCanNavigate If navigation should be checked.
 * @property reciprocalChance 1 in reciprocalChance chance of not activating on any tick.
 * @property targetFilter     The filter for targets to match.
 */
data class EcoTargetGoalNearestAttackable(
    val targets: Set<(Entity) -> Boolean>,
    val checkVisibility: Boolean,
    val checkCanNavigate: Boolean,
    val reciprocalChance: Int,
    val targetFilter: (LivingEntity) -> Boolean = { true }
) : EcoTargetGoal<Raider> {
    override val key: String
        get() = "minecraft:nearest_attackable"
}
