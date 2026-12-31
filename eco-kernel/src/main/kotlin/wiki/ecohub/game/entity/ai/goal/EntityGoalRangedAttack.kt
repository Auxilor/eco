package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Ranged attack.
 *
 * Only supports mobs that have ranged attacks.
 *
 * @property speed       The speed.
 * @property minInterval The minimum interval between attacks (in ticks).
 * @property maxInterval The maximum interval between attacks (in ticks).
 * @property maxRange    The max range at which to attack.
 */
data class EntityGoalRangedAttack(
    val speed: Double,
    val minInterval: Int,
    val maxInterval: Int,
    val maxRange: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalRangedAttack>(NamespacedKey.minecraft("ranged_attack")) {
        override val description = "Allows an entity to perform ranged attacks."
        override val additionalInfo = listOf("Can only be applied to mobs that have ranged attacks.")

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move while attacking.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
            require(
                name = "minInterval",
                message = "You must specify the min interval!",
                description = "The minimum interval between attacks, in ticks.",
                type = ArgType.INT,
                example = "20"
            )
            require(
                name = "maxInterval",
                message = "You must specify the max interval!",
                description = "The maximum interval between attacks, in ticks.",
                type = ArgType.INT,
                example = "40"
            )
            require(
                name = "range",
                message = "You must specify the range!",
                description = "The maximum range at which to attack.",
                type = ArgType.DOUBLE,
                example = "30"
            )
        }

        override fun create(config: Config): EntityGoalRangedAttack {
            return EntityGoalRangedAttack(
                speed = config.getDouble("speed"),
                minInterval = config.getInt("minInterval"),
                maxInterval = config.getInt("maxInterval"),
                maxRange = config.getDouble("range")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRangedAttack> = Deserializer()
    }
}
