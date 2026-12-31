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
 * Allows the entity to create paths around the village.
 *
 * @property speed               The speed at which to move through the village.
 * @property onlyAtNight         If the entity can only move through village at night.
 * @property distance            The distance to move through the village.
 * @property canPassThroughDoors If the entity can pass through doors.
 */
data class EntityGoalMoveThroughVillage(
    val speed: Double,
    val onlyAtNight: Boolean,
    val distance: Int,
    val canPassThroughDoors: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalMoveThroughVillage>(NamespacedKey.minecraft("move_through_village")) {
        override val description = "Allows an entity to create paths around a village."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move through the village.",
                type = ArgType.DOUBLE,
                example = "0.8"
            )
            require(
                name = "onlyAtNight",
                message = "You must specify if the entity can only move through the village at night!",
                description = "If the entity can only move through the village at night.",
                type = ArgType.BOOLEAN,
                example = "false"
            )
            require(
                name = "distance",
                message = "You must specify the distance!",
                description = "The distance to move through the village.",
                type = ArgType.INT,
                example = "20"
            )
            require(
                name = "canPassThroughDoors",
                message = "You must specify if the entity can pass through doors!",
                description = "If the entity can pass through doors.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
        }

        override fun create(config: Config): EntityGoalMoveThroughVillage {
            return EntityGoalMoveThroughVillage(
                config.getDouble("speed"),
                config.getBool("onlyAtNight"),
                config.getInt("distance"),
                config.getBool("canPassThroughDoors")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveThroughVillage> = Deserializer()
    }
}
