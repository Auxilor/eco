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
 * Allows a raider to attack the closest target within a given subset of specific target types,
 * using the witch variant of the nearest attackable goal.
 *
 * @property target           The type of entities to attack.
 * @property checkVisibility  If visibility should be checked.
 * @property checkCanNavigate If navigation should be checked.
 * @property reciprocalChance 1 in reciprocalChance chance of not activating on any tick.
 * @property targetFilter     The filter for targets to match.
 */
data class TargetGoalNearestAttackableWitch(
    val target: TestableEntity,
    val checkVisibility: Boolean,
    val checkCanNavigate: Boolean,
    val reciprocalChance: Int,
    val targetFilter: Predicate<LivingEntity>
) : TargetGoal<Raider> {
    /**
     * Create a new target goal.
     *
     * @param target           The type of entities to attack.
     * @param checkVisibility  If visibility should be checked.
     * @param checkCanNavigate If navigation should be checked.
     * @param reciprocalChance 1 in reciprocalChance chance of not activating on any tick.
     */
    constructor(
        target: TestableEntity,
        checkVisibility: Boolean,
        checkCanNavigate: Boolean,
        reciprocalChance: Int
    ) : this(target, checkVisibility, checkCanNavigate, reciprocalChance, Predicate { true })

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalNearestAttackableWitch>(NamespacedKey.minecraft("nearest_attackable_witch")) {
        override val description = "Allows a raider to attack the closest matching target, using the witch variant of the nearest attackable goal."
        override val additionalInfo = listOf("Can only be applied to raiders.")

        override val arguments = arguments {
            require(
                name = "target",
                message = "You must specify the target!",
                description = "An entity lookup string for the entities to attack.",
                type = ArgType.ENTITY,
                example = "player"
            )
            require(
                name = "checkVisibility",
                message = "You must specify if visibility should be checked!",
                description = "If visibility should be checked.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
            require(
                name = "checkCanNavigate",
                message = "You must specify if navigation should be checked!",
                description = "If navigation should be checked.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
            require(
                name = "reciprocalChance",
                message = "You must specify the reciprocal chance!",
                description = "The goal has a 1 in this number chance of activating on any given tick.",
                type = ArgType.INT,
                example = "5"
            )
            optional(
                name = "targetFilter",
                description = "An entity lookup string that targets must also match.",
                type = ArgType.ENTITY,
                example = "player health:10"
            )
        }

        override fun create(config: Config): TargetGoalNearestAttackableWitch {
            if (config.has("targetFilter")) {
                val filter = Entities.lookup(config.getString("targetFilter"))

                return TargetGoalNearestAttackableWitch(
                    target = Entities.lookup(config.getString("target")),
                    checkVisibility = config.getBool("checkVisibility"),
                    checkCanNavigate = config.getBool("checkCanNavigate"),
                    reciprocalChance = config.getInt("reciprocalChance"),
                    targetFilter = filter::matches
                )
            } else {
                return TargetGoalNearestAttackableWitch(
                    target = Entities.lookup(config.getString("target")),
                    checkVisibility = config.getBool("checkVisibility"),
                    checkCanNavigate = config.getBool("checkCanNavigate"),
                    reciprocalChance = config.getInt("reciprocalChance")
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
        val DESERIALIZER: KeyedDeserializer<TargetGoalNearestAttackableWitch> = Deserializer()
    }
}
