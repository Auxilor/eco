package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Tameable
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.lookup.TestableEntity
import java.util.function.Predicate

/**
 * Allows a tameable entity to target a random matching entity, as long as it is not tamed.
 *
 * @property target          The types of entities to heal.
 * @property checkVisibility If visibility should be checked.
 * @property targetFilter    The filter for targets to match.
 */
data class TargetGoalNonTameRandom(
    val target: TestableEntity,
    val checkVisibility: Boolean,
    val targetFilter: Predicate<LivingEntity>
) : TargetGoal<Tameable> {
    /**
     * Create a new target goal.
     *
     * @param target          The types of entities to target.
     * @param checkVisibility If visibility should be checked.
     */
    constructor(
        target: TestableEntity,
        checkVisibility: Boolean
    ) : this(target, checkVisibility, Predicate { true })

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<TargetGoalNonTameRandom> {
        override fun deserialize(config: Config): TargetGoalNonTameRandom? {
            if (!(config.has("target") && config.has("checkVisibility"))) {
                return null
            }

            if (config.has("targetFilter")) {
                val filter = Entities.lookup(config.getString("targetFilter"))

                return TargetGoalNonTameRandom(
                    Entities.lookup(config.getString("target")),
                    config.getBool("checkVisibility"),
                    filter::matches
                )
            } else {
                return TargetGoalNonTameRandom(
                    Entities.lookup(config.getString("target")),
                    config.getBool("checkVisibility")
                )
            }
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("non_tame_random")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalNonTameRandom> = Deserializer()
    }
}
