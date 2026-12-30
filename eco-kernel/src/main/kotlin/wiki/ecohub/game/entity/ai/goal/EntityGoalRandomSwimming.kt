package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to swim in a random point in water.
 *
 * @property speed    The speed at which to move around.
 * @property interval The amount of ticks to wait (on average) between swimming around.
 */
data class EntityGoalRandomSwimming(
    val speed: Double,
    val interval: Int
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalRandomSwimming> {
        override fun deserialize(config: Config): EntityGoalRandomSwimming? {
            if (!(config.has("speed") && config.has("interval"))) {
                return null
            }

            return EntityGoalRandomSwimming(
                config.getDouble("speed"),
                config.getInt("interval")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("random_swimming")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRandomSwimming> = Deserializer()
    }
}
