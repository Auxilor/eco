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
 * Allows an entity to choose a random direction to walk towards.
 *
 * @property speed      The speed at which to move around.
 * @property interval   The amount of ticks to wait (on average) between strolling around.
 * @property canDespawn If the entity can despawn.
 */
data class EntityGoalRandomStroll(
    val speed: Double,
    val interval: Int,
    val canDespawn: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalRandomStroll>(NamespacedKey.minecraft("random_stroll")) {
        override val description = "Allows an entity to choose a random direction to walk towards."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move around.",
                type = ArgType.DOUBLE,
                example = "0.4"
            )
            require(
                name = "interval",
                message = "You must specify the interval!",
                description = "The average time to wait between strolling around, in ticks.",
                type = ArgType.INT,
                example = "80"
            )
            require(
                name = "canDespawn",
                message = "You must specify if the entity can despawn!",
                description = "If the entity can despawn.",
                type = ArgType.BOOLEAN,
                example = "false"
            )
        }

        override fun create(config: Config): EntityGoalRandomStroll {
            return EntityGoalRandomStroll(
                config.getDouble("speed"),
                config.getInt("interval"),
                config.getBool("canDespawn")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRandomStroll> = Deserializer()
    }
}
