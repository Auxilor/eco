package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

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
    private class Deserializer : KeyedDeserializer<EntityGoalOpenDoors> {
        override fun deserialize(config: Config): EntityGoalOpenDoors? {
            if (!config.has("delayClosing")) {
                return null
            }

            return EntityGoalOpenDoors(
                config.getBool("delayClosing")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("open_doors")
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
