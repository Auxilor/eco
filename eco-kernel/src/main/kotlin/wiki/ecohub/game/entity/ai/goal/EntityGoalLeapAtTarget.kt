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
 * Allows an entity to jump towards a target.
 *
 * @property velocity The leap velocity.
 */
data class EntityGoalLeapAtTarget(
    val velocity: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalLeapAtTarget>(NamespacedKey.minecraft("leap_at_target")) {
        override val description = "Allows an entity to jump towards a target."

        override val arguments = arguments {
            require(
                name = "velocity",
                message = "You must specify the velocity!",
                description = "The leap velocity.",
                type = ArgType.DOUBLE,
                example = "2"
            )
        }

        override fun create(config: Config): EntityGoalLeapAtTarget {
            return EntityGoalLeapAtTarget(
                config.getDouble("velocity")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalLeapAtTarget> = Deserializer()
    }
}
