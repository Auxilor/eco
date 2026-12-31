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
 * Allows an entity to move towards a target.
 *
 * @property speed       The speed at which to move towards the target.
 * @property maxDistance The maximum distance the target can be where the entity will still move towards it.
 */
data class EntityGoalMoveTowardsTarget(
    val speed: Double,
    val maxDistance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalMoveTowardsTarget>(NamespacedKey.minecraft("move_towards_target")) {
        override val description = "Allows an entity to move towards a target."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move towards the target.",
                type = ArgType.DOUBLE,
                example = "1.3"
            )
            require(
                name = "maxDistance",
                message = "You must specify the max distance!",
                description = "The maximum distance the target can be where the entity will still move towards it.",
                type = ArgType.DOUBLE,
                example = "24"
            )
        }

        override fun create(config: Config): EntityGoalMoveTowardsTarget {
            return EntityGoalMoveTowardsTarget(
                speed = config.getDouble("speed"),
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
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveTowardsTarget> = Deserializer()
    }
}
