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
 * Allows an entity to interact and open a door.
 *
 * @property delayClosing If closing the door should be delayed.
 */
data class EntityGoalOpenDoors(
    val delayClosing: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalOpenDoors>(NamespacedKey.minecraft("open_doors")) {
        override val description = "Allows an entity to open doors."

        override val arguments = arguments {
            require(
                name = "delayClosing",
                message = "You must specify if closing the door should be delayed!",
                description = "If closing the door should be delayed.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
        }

        override fun create(config: Config): EntityGoalOpenDoors {
            return EntityGoalOpenDoors(
                config.getBool("delayClosing")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalOpenDoors> = Deserializer()
    }
}
