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
 * Allows an entity to react when it receives damage.
 *
 * @property speed The speed at which to panic.
 */
data class EntityGoalPanic(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalPanic>(NamespacedKey.minecraft("panic")) {
        override val description = "Makes an entity panic when it receives damage."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to panic.",
                type = ArgType.DOUBLE,
                example = "1.9"
            )
        }

        override fun create(config: Config): EntityGoalPanic {
            return EntityGoalPanic(
                config.getDouble("speed")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalPanic> = Deserializer()
    }
}
