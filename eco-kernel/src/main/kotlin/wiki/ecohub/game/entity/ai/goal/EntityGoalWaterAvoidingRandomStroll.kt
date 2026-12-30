package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Stroll randomly while avoiding water.
 *
 * @property speed  The speed.
 * @property chance The chance to stroll every tick, between 0 and 1.
 */
data class EntityGoalWaterAvoidingRandomStroll(
    val speed: Double,
    val chance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalWaterAvoidingRandomStroll> {
        override fun deserialize(config: Config): EntityGoalWaterAvoidingRandomStroll? {
            if (!(config.has("speed") && config.has("chance"))) {
                return null
            }

            return EntityGoalWaterAvoidingRandomStroll(
                speed = config.getDouble("speed"),
                chance = config.getDouble("chance")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("water_avoiding_random_stroll")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalWaterAvoidingRandomStroll> = Deserializer()
    }
}
