package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Wolf
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows a wolf to beg.
 *
 * @property distance The distance at which to beg from.
 */
data class EntityGoalWolfBeg(
    val distance: Double
) : EntityGoal<Wolf> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalWolfBeg> {
        override fun deserialize(config: Config): EntityGoalWolfBeg? {
            if (!config.has("distance")) {
                return null
            }

            return EntityGoalWolfBeg(
                config.getDouble("distance")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("wolf_beg")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalWolfBeg> = Deserializer()
    }
}
