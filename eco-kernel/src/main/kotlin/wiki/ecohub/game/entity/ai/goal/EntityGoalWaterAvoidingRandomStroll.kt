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
 * Stroll randomly while avoiding water.
 *
 * @property speed  The speed.
 * @property chance The chance to stroll every tick, between 0 and 1.
 */
data class EntityGoalWaterAvoidingRandomStroll(
    val speed: Double,
    val chance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalWaterAvoidingRandomStroll>(NamespacedKey.minecraft("water_avoiding_random_stroll")) {
        override val description = "Makes an entity stroll randomly while avoiding water."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to stroll around.",
                type = ArgType.DOUBLE,
                example = "0.6"
            )
            require(
                name = "chance",
                message = "You must specify the chance!",
                description = "The chance to stroll every tick, between 0 and 1.",
                type = ArgType.DOUBLE,
                example = "0.1"
            )
        }

        override fun create(config: Config): EntityGoalWaterAvoidingRandomStroll {
            return EntityGoalWaterAvoidingRandomStroll(
                speed = config.getDouble("speed"),
                chance = config.getDouble("chance")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalWaterAvoidingRandomStroll> = Deserializer()
    }
}
