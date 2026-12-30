package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to move towards a target.
 *
 * @property speed       The speed at which to move towards the target.
 * @property maxDistance The maximum distance the target can be where the entity will still move towards it.
 */
data class EntityGoalMoveTowardsTarget(
    val speed: Double,
    val maxDistance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalMoveTowardsTarget> {
        override fun deserialize(config: Config): EntityGoalMoveTowardsTarget? {
            if (!(config.has("speed") && config.has("maxDistance"))) {
                return null
            }

            return EntityGoalMoveTowardsTarget(
                speed = config.getDouble("speed"),
                maxDistance = config.getDouble("maxDistance")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("move_towards_target")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveTowardsTarget> = Deserializer()
    }
}
