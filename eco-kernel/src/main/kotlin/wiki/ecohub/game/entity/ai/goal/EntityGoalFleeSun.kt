package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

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
    private class Deserializer : KeyedDeserializer<EntityGoalFleeSun> {
        override fun deserialize(config: Config): EntityGoalFleeSun? {
            if (!config.has("speed")) {
                return null
            }

            return EntityGoalFleeSun(
                config.getDouble("speed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("flee_sun")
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
