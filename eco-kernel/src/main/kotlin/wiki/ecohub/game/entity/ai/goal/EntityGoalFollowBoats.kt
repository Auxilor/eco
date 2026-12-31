package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Follow boats.
 */
class EntityGoalFollowBoats : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalFollowBoats

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalFollowBoats[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalFollowBoats>(NamespacedKey.minecraft("follow_boats")) {
        override val description = "Allows an entity to follow boats in water."

        override fun create(config: Config): EntityGoalFollowBoats = EntityGoalFollowBoats()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalFollowBoats> = Deserializer()
    }
}
