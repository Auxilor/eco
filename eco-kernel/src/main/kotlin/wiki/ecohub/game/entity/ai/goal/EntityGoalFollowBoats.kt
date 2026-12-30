package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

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
    private class Deserializer : KeyedDeserializer<EntityGoalFollowBoats> {
        override fun deserialize(config: Config): EntityGoalFollowBoats = EntityGoalFollowBoats()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("follow_boats")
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
