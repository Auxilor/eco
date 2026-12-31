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
 * Will make the entity actively avoid the sunlight.
 *
 * @property speed The speed at which to flee.
 */
data class EntityGoalFleeSun(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalFleeSun>(NamespacedKey.minecraft("flee_sun")) {
        override val description = "Makes an entity actively avoid sunlight."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to flee.",
                type = ArgType.DOUBLE,
                example = "2"
            )
        }

        override fun create(config: Config): EntityGoalFleeSun {
            return EntityGoalFleeSun(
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
        val DESERIALIZER: KeyedDeserializer<EntityGoalFleeSun> = Deserializer()
    }
}
