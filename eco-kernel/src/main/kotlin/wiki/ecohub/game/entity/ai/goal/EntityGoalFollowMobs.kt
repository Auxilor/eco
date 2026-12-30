package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to follow and gather around all types of mobs, both hostile and neutral mobs.
 *
 * @property speed       The speed at which to follow.
 * @property minDistance The minimum follow distance.
 * @property maxDistance The maximum follow distance.
 */
data class EntityGoalFollowMobs(
    val speed: Double,
    val minDistance: Double,
    val maxDistance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalFollowMobs> {
        override fun deserialize(config: Config): EntityGoalFollowMobs? {
            if (!(config.has("speed") && config.has("minDistance") && config.has("maxDistance"))) {
                return null
            }

            return EntityGoalFollowMobs(
                speed = config.getDouble("speed"),
                minDistance = config.getDouble("minDistance"),
                maxDistance = config.getDouble("maxDistance")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("follow_mobs")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalFollowMobs> = Deserializer()
    }
}
