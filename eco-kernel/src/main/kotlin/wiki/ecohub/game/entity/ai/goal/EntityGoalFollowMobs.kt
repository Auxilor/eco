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
 * Allows an entity to follow and gather around all types of mobs, both hostile and neutral mobs.
 *
 * @property speed       The speed at which to follow.
 * @property minDistance The minimum follow distance.
 * @property maxDistance The maximum follow distance.
 */
data class EntityGoalFollowMobs(
    val speed: Double,
    val minDistance: Double,
    val maxDistance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalFollowMobs>(NamespacedKey.minecraft("follow_mobs")) {
        override val description = "Allows an entity to follow and gather around all types of mobs, both hostile and neutral."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to follow.",
                type = ArgType.DOUBLE,
                example = "1"
            )
            require(
                name = "minDistance",
                message = "You must specify the min distance!",
                description = "The minimum follow distance.",
                type = ArgType.DOUBLE,
                example = "2"
            )
            require(
                name = "maxDistance",
                message = "You must specify the max distance!",
                description = "The maximum follow distance.",
                type = ArgType.DOUBLE,
                example = "10"
            )
        }

        override fun create(config: Config): EntityGoalFollowMobs {
            return EntityGoalFollowMobs(
                speed = config.getDouble("speed"),
                minDistance = config.getDouble("minDistance"),
                maxDistance = config.getDouble("maxDistance")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalFollowMobs> = Deserializer()
    }
}
