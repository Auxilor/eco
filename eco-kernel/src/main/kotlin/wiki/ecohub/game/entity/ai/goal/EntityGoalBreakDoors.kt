package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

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
    private class Deserializer : KeyedDeserializer<EntityGoalBreakDoors> {
        override fun deserialize(config: Config): EntityGoalBreakDoors? {
            if (!config.has("ticks")) {
                return null
            }

            return EntityGoalBreakDoors(
                config.getInt("ticks")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("break_doors")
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
