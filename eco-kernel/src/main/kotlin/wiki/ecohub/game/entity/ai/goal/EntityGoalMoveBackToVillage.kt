package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to navigate and search for a nearby village.
 *
 * @property speed      The speed at which to move back to the village.
 * @property canDespawn If the entity can despawn.
 */
data class EntityGoalMoveBackToVillage(
    val speed: Double,
    val canDespawn: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalMoveBackToVillage> {
        override fun deserialize(config: Config): EntityGoalMoveBackToVillage? {
            if (!(config.has("speed") && config.has("canDespawn"))) {
                return null
            }

            return EntityGoalMoveBackToVillage(
                config.getDouble("speed"),
                config.getBool("canDespawn")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("move_back_to_village")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveBackToVillage> = Deserializer()
    }
}
