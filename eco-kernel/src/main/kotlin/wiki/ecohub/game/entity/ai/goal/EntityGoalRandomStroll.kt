package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to choose a random direction to walk towards.
 *
 * @property speed      The speed at which to move around.
 * @property interval   The amount of ticks to wait (on average) between strolling around.
 * @property canDespawn If the entity can despawn.
 */
data class EntityGoalRandomStroll(
    val speed: Double,
    val interval: Int,
    val canDespawn: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalRandomStroll> {
        override fun deserialize(config: Config): EntityGoalRandomStroll? {
            if (!(config.has("speed") && config.has("interval") && config.has("canDespawn"))) {
                return null
            }

            return EntityGoalRandomStroll(
                config.getDouble("speed"),
                config.getInt("interval"),
                config.getBool("canDespawn")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("random_stroll")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRandomStroll> = Deserializer()
    }
}
