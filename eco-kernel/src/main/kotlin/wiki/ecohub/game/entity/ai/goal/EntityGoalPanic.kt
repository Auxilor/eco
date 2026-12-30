package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to react when it receives damage.
 *
 * @property speed The speed at which to panic.
 */
data class EntityGoalPanic(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalPanic> {
        override fun deserialize(config: Config): EntityGoalPanic? {
            if (!config.has("speed")) {
                return null
            }

            return EntityGoalPanic(
                config.getDouble("speed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("panic")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalPanic> = Deserializer()
    }
}
