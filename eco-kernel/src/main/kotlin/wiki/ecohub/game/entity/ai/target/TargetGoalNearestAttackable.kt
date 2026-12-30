package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Raider
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.lookup.TestableEntity
import java.util.function.Predicate

/**
 * Allows an entity to attack the closest target within a given subset of specific target types.
 *
 * @property targets          The type of entities to attack.
 * @property checkVisibility  If visibility should be checked.
 * @property checkCanNavigate If navigation should be checked.
 * @property reciprocalChance 1 in reciprocalChance chance of not activating on any tick.
 * @property targetFilter     The filter for targets to match.
 */
data class TargetGoalNearestAttackable(
    val targets: Set<TestableEntity>,
    val checkVisibility: Boolean,
    val checkCanNavigate: Boolean,
    val reciprocalChance: Int,
    val targetFilter: Predicate<LivingEntity>
) : TargetGoal<Raider> {
    /**
     * Create a new target goal.
     *
     * @param targets          The types of entities to attack.
     * @param checkVisibility  If visibility should be checked.
     * @param checkCanNavigate If navigation should be checked.
     * @param reciprocalChance 1 in reciprocalChance chance of not activating on any tick.
     */
    constructor(
        targets: Set<TestableEntity>,
        checkVisibility: Boolean,
        checkCanNavigate: Boolean,
        reciprocalChance: Int
    ) : this(targets, checkVisibility, checkCanNavigate, reciprocalChance, Predicate { true })

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<TargetGoalNearestAttackable> {
        override fun deserialize(config: Config): TargetGoalNearestAttackable? {
            if (listOf("target", "checkVisibility", "checkCanNavigate", "reciprocalChance").any { !config.has(it) }) {
                return null
            }

            val targets = config.getStrings("target")
                .map(Entities::lookup)
                .toSet()

            if (config.has("targetFilter")) {
                val filter = Entities.lookup(config.getString("targetFilter"))

                return TargetGoalNearestAttackable(
                    targets,
                    checkVisibility = config.getBool("checkVisibility"),
                    checkCanNavigate = config.getBool("checkCanNavigate"),
                    reciprocalChance = config.getInt("reciprocalChance"),
                    targetFilter = filter::matches
                )
            } else {
                return TargetGoalNearestAttackable(
                    targets,
                    checkVisibility = config.getBool("checkVisibility"),
                    checkCanNavigate = config.getBool("checkCanNavigate"),
                    reciprocalChance = config.getInt("reciprocalChance")
                )
            }
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("nearest_attackable")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalNearestAttackable> = Deserializer()
    }
}
