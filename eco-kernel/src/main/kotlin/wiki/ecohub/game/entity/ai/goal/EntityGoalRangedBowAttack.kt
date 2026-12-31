package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Monster
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Ranged attack.
 *
 * Only supports monsters that have bow attacks.
 *
 * @property speed    The speed.
 * @property interval The interval between attacks (in ticks).
 * @property range    The max range at which to attack.
 */
data class EntityGoalRangedBowAttack(
    val speed: Double,
    val interval: Int,
    val range: Double
) : EntityGoal<Monster> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalRangedBowAttack>(NamespacedKey.minecraft("ranged_bow_attack")) {
        override val description = "Allows an entity to perform ranged bow attacks."
        override val additionalInfo = listOf("Can only be applied to monsters that have bow attacks.")

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move while attacking.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
            require(
                name = "interval",
                message = "You must specify the interval!",
                description = "The interval between attacks, in ticks.",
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

        override fun create(config: Config): EntityGoalRangedBowAttack {
            return EntityGoalRangedBowAttack(
                config.getDouble("speed"),
                config.getInt("interval"),
                config.getDouble("range")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRangedBowAttack> = Deserializer()
    }
}
