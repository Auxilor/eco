package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to float on water.
 */
class EntityGoalFloat : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalFloat

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalFloat[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalFloat> {
        override fun deserialize(config: Config): EntityGoalFloat = EntityGoalFloat()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("float")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalFloat> = Deserializer()
    }
}
