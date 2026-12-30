package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Monster
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Ranged attack.
 *
 * Only supports monsters that have bow attacks.
 *
 * @property speed    The speed.
 * @property interval The interval between attacks (in ticks).
 * @property range    The max range at which to attack.
 */
data class EntityGoalRangedBowAttack(
    val speed: Double,
    val interval: Int,
    val range: Double
) : EntityGoal<Monster> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalRangedBowAttack> {
        override fun deserialize(config: Config): EntityGoalRangedBowAttack? {
            if (!(config.has("speed") && config.has("interval") && config.has("range"))) {
                return null
            }

            return EntityGoalRangedBowAttack(
                config.getDouble("speed"),
                config.getInt("interval"),
                config.getDouble("range")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("ranged_bow_attack")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRangedBowAttack> = Deserializer()
    }
}
