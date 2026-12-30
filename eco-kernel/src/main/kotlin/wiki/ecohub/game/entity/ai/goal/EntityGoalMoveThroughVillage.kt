package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows the entity to create paths around the village.
 *
 * @property speed               The speed at which to move through the village.
 * @property onlyAtNight         If the entity can only move through village at night.
 * @property distance            The distance to move through the village.
 * @property canPassThroughDoors If the entity can pass through doors.
 */
data class EntityGoalMoveThroughVillage(
    val speed: Double,
    val onlyAtNight: Boolean,
    val distance: Int,
    val canPassThroughDoors: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalMoveThroughVillage> {
        override fun deserialize(config: Config): EntityGoalMoveThroughVillage? {
            if (listOf("speed", "onlyAtNight", "distance", "canPassThroughDoors").any { !config.has(it) }) {
                return null
            }

            return EntityGoalMoveThroughVillage(
                config.getDouble("speed"),
                config.getBool("onlyAtNight"),
                config.getInt("distance"),
                config.getBool("canPassThroughDoors")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("move_through_village")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveThroughVillage> = Deserializer()
    }
}
