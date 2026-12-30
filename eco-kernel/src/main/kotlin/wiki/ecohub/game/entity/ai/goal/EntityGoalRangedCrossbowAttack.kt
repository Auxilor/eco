package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Monster
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Ranged attack.
 *
 * Only supports monsters that have crossbow attacks.
 *
 * @property speed The speed.
 * @property range The max range at which to attack.
 */
data class EntityGoalRangedCrossbowAttack(
    val speed: Double,
    val range: Double
) : EntityGoal<Monster> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalRangedCrossbowAttack> {
        override fun deserialize(config: Config): EntityGoalRangedCrossbowAttack? {
            if (!(config.has("speed") && config.has("range"))) {
                return null
            }

            return EntityGoalRangedCrossbowAttack(
                speed = config.getDouble("speed"),
                range = config.getDouble("range")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("ranged_crossbow_attack")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRangedCrossbowAttack> = Deserializer()
    }
}
