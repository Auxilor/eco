package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Allows an entity to choose a random direction to look in for a random duration within a range.
 */
class EntityGoalRandomLookAround : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalRandomLookAround

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalRandomLookAround[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalRandomLookAround>(NamespacedKey.minecraft("random_look_around")) {
        override val description = "Allows an entity to look in a random direction for a random duration."

        override fun create(config: Config): EntityGoalRandomLookAround = EntityGoalRandomLookAround()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRandomLookAround> = Deserializer()
    }
}
