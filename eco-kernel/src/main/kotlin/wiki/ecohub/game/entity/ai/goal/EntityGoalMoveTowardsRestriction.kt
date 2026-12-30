package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Move towards restriction.
 *
 * @property speed The speed at which to move towards the restriction.
 */
data class EntityGoalMoveTowardsRestriction(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalMoveTowardsRestriction> {
        override fun deserialize(config: Config): EntityGoalMoveTowardsRestriction? {
            if (!config.has("speed")) {
                return null
            }

            return EntityGoalMoveTowardsRestriction(
                config.getDouble("speed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("move_towards_restriction")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveTowardsRestriction> = Deserializer()
    }
}
