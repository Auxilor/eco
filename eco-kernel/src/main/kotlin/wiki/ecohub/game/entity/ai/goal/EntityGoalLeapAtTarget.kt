package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to jump towards a target.
 *
 * @property velocity The leap velocity.
 */
data class EntityGoalLeapAtTarget(
    val velocity: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalLeapAtTarget> {
        override fun deserialize(config: Config): EntityGoalLeapAtTarget? {
            if (!config.has("velocity")) {
                return null
            }

            return EntityGoalLeapAtTarget(
                config.getDouble("velocity")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("leap_at_target")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalLeapAtTarget> = Deserializer()
    }
}
