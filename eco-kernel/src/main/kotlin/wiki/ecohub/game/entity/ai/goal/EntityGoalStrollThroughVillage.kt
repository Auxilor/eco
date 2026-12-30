package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows the entity to create paths around the village.
 *
 * @property searchRange The search range.
 */
data class EntityGoalStrollThroughVillage(
    val searchRange: Int
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalStrollThroughVillage> {
        override fun deserialize(config: Config): EntityGoalStrollThroughVillage? {
            if (!config.has("searchRange")) {
                return null
            }

            return EntityGoalStrollThroughVillage(
                config.getInt("searchRange")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("stroll_through_village")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalStrollThroughVillage> = Deserializer()
    }
}
