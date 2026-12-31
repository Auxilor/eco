package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Raider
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
 * Allows a raider to target the nearest raider that it can heal.
 *
 * @property target          The types of entities to heal.
 * @property checkVisibility If visibility should be checked.
 * @property targetFilter    The filter for targets to match.
 */
data class TargetGoalNearestHealableRaider(
    val target: TestableEntity,
    val checkVisibility: Boolean,
    val targetFilter: Predicate<LivingEntity>
) : TargetGoal<Raider> {
    /**
     * Create a new target goal.
     *
     * @param target          The types of entities to heal.
     * @param checkVisibility If visibility should be checked.
     */
    constructor(
        target: TestableEntity,
        checkVisibility: Boolean
    ) : this(target, checkVisibility, Predicate { true })

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalNearestHealableRaider>(NamespacedKey.minecraft("nearest_healable_raider")) {
        override val description = "Allows a raider to target the nearest raider that it can heal."
        override val additionalInfo = listOf("Can only be applied to raiders.")

        override val arguments = arguments {
            require(
                name = "target",
                message = "You must specify the target!",
                description = "An entity lookup string for the entities to heal.",
                type = ArgType.ENTITY,
                example = "illusioner"
            )
            require(
                name = "checkVisibility",
                message = "You must specify if visibility should be checked!",
                description = "If visibility should be checked.",
                type = ArgType.BOOLEAN,
                example = "false"
            )
            optional(
                name = "targetFilter",
                description = "An entity lookup string that targets must also match.",
                type = ArgType.ENTITY,
                example = "illusioner health:2"
            )
        }

        override fun create(config: Config): TargetGoalNearestHealableRaider {
            if (config.has("targetFilter")) {
                val filter = Entities.lookup(config.getString("targetFilter"))

                return TargetGoalNearestHealableRaider(
                    Entities.lookup(config.getString("target")),
                    config.getBool("checkVisibility"),
                    filter::matches
                )
            } else {
                return TargetGoalNearestHealableRaider(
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
        val DESERIALIZER: KeyedDeserializer<TargetGoalNearestHealableRaider> = Deserializer()
    }
}
