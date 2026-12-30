package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Animals
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows animals to breed.
 *
 * @property speed The speed at which to move to a partner.
 */
data class EntityGoalBreed(
    val speed: Double
) : EntityGoal<Animals> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalBreed> {
        override fun deserialize(config: Config): EntityGoalBreed? {
            if (!config.has("speed")) {
                return null
            }

            return EntityGoalBreed(
                config.getDouble("speed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("breed")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalBreed> = Deserializer()
    }
}
