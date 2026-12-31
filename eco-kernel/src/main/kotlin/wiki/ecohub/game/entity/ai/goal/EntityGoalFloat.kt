package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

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
    private class Deserializer : EntityGoalDeserializer<EntityGoalFloat>(NamespacedKey.minecraft("float")) {
        override val description = "Allows an entity to float in water."

        override fun create(config: Config): EntityGoalFloat = EntityGoalFloat()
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
