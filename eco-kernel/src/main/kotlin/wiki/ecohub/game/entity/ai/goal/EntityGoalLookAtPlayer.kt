package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to look at the player by rotating the head bone pose within a set limit.
 *
 * @property range  The range at which to look at the player.
 * @property chance The chance to look at the player, between 0 and 1.
 */
data class EntityGoalLookAtPlayer(
    val range: Double,
    val chance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalLookAtPlayer> {
        override fun deserialize(config: Config): EntityGoalLookAtPlayer? {
            if (!(config.has("range") && config.has("chance"))) {
                return null
            }

            return EntityGoalLookAtPlayer(
                range = config.getDouble("range"),
                chance = config.getDouble("chance")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("look_at_player")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalLookAtPlayer> = Deserializer()
    }
}
