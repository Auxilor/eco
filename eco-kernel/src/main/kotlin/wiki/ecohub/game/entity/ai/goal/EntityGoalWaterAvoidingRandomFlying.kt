package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Fly randomly while avoiding water.
 *
 * @property speed The speed.
 */
data class EntityGoalWaterAvoidingRandomFlying(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalWaterAvoidingRandomFlying> {
        override fun deserialize(config: Config): EntityGoalWaterAvoidingRandomFlying? {
            if (!config.has("speed")) {
                return null
            }

            return EntityGoalWaterAvoidingRandomFlying(
                config.getDouble("speed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("water_avoiding_random_flying")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalWaterAvoidingRandomFlying> = Deserializer()
    }
}
