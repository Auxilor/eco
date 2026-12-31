package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Tameable
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.TargetGoalDeserializer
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
    private class Deserializer : TargetGoalDeserializer<TargetGoalNonTameRandom>(NamespacedKey.minecraft("non_tame_random")) {
        override val description = "Makes a tameable entity target a random matching entity, as long as it is not tamed."
        override val additionalInfo = listOf("Can only be applied to tameable mobs.")

        override val arguments = arguments {
            require(
                name = "target",
                message = "You must specify the target!",
                description = "An entity lookup string for the entities to attack.",
                type = ArgType.ENTITY,
                example = "cow"
            )
            require(
                name = "checkVisibility",
                message = "You must specify if visibility should be checked!",
                description = "If visibility should be checked.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
            optional(
                name = "targetFilter",
                description = "An entity lookup string that targets must also match.",
                type = ArgType.ENTITY,
                example = "cow baby"
            )
        }

        override fun create(config: Config): TargetGoalNonTameRandom {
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
