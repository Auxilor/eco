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
 * Allows an entity to swim in a random point in water.
 *
 * @property speed    The speed at which to move around.
 * @property interval The amount of ticks to wait (on average) between swimming around.
 */
data class EntityGoalRandomSwimming(
    val speed: Double,
    val interval: Int
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalRandomSwimming>(NamespacedKey.minecraft("random_swimming")) {
        override val description = "Allows an entity to swim to a random point in water."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move around.",
                type = ArgType.DOUBLE,
                example = "0.6"
            )
            require(
                name = "interval",
                message = "You must specify the interval!",
                description = "The average time to wait between swimming around, in ticks.",
                type = ArgType.INT,
                example = "100"
            )
        }

        override fun create(config: Config): EntityGoalRandomSwimming {
            return EntityGoalRandomSwimming(
                config.getDouble("speed"),
                config.getInt("interval")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRandomSwimming> = Deserializer()
    }
}
