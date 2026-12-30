package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Ranged attack.
 *
 * Only supports mobs that have ranged attacks.
 *
 * @property speed       The speed.
 * @property minInterval The minimum interval between attacks (in ticks).
 * @property maxInterval The maximum interval between attacks (in ticks).
 * @property maxRange    The max range at which to attack.
 */
data class EntityGoalRangedAttack(
    val speed: Double,
    val minInterval: Int,
    val maxInterval: Int,
    val maxRange: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalRangedAttack> {
        override fun deserialize(config: Config): EntityGoalRangedAttack? {
            if (listOf("speed", "minInterval", "maxInterval", "range").any { !config.has(it) }) {
                return null
            }

            return EntityGoalRangedAttack(
                speed = config.getDouble("speed"),
                minInterval = config.getInt("minInterval"),
                maxInterval = config.getInt("maxInterval"),
                maxRange = config.getDouble("range")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("ranged_attack")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRangedAttack> = Deserializer()
    }
}
