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
 * Allows an entity to break down doors.
 *
 * @property ticks The time taken to break the door. Minimum value is 240, as set by the game.
 */
data class EntityGoalBreakDoors(
    val ticks: Int
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalBreakDoors>(NamespacedKey.minecraft("break_doors")) {
        override val description = "Allows an entity to break down doors."

        override val arguments = arguments {
            require(
                name = "ticks",
                message = "You must specify the ticks!",
                description = "The time taken to break the door, in ticks. The minimum is 240, as set by the game.",
                type = ArgType.INT,
                example = "240"
            )
        }

        override fun create(config: Config): EntityGoalBreakDoors {
            return EntityGoalBreakDoors(
                config.getInt("ticks")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalBreakDoors> = Deserializer()
    }
}
