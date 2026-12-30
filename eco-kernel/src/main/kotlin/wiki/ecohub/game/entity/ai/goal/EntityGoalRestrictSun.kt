package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to actively avoid direct sunlight.
 */
class EntityGoalRestrictSun : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalRestrictSun

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalRestrictSun[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalRestrictSun> {
        override fun deserialize(config: Config): EntityGoalRestrictSun = EntityGoalRestrictSun()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("restrict_sun")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRestrictSun> = Deserializer()
    }
}
