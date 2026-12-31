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
 * Fly randomly while avoiding water.
 *
 * @property speed The speed.
 */
data class EntityGoalWaterAvoidingRandomFlying(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalWaterAvoidingRandomFlying>(NamespacedKey.minecraft("water_avoiding_random_flying")) {
        override val description = "Makes an entity fly randomly while avoiding water."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to fly around.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
        }

        override fun create(config: Config): EntityGoalWaterAvoidingRandomFlying {
            return EntityGoalWaterAvoidingRandomFlying(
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
        val DESERIALIZER: KeyedDeserializer<EntityGoalWaterAvoidingRandomFlying> = Deserializer()
    }
}
