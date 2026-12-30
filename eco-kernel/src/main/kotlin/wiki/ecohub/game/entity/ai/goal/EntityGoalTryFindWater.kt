package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an entity to move to water when on land.
 */
class EntityGoalTryFindWater : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalTryFindWater

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalTryFindWater[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalTryFindWater> {
        override fun deserialize(config: Config): EntityGoalTryFindWater = EntityGoalTryFindWater()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("try_find_water")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalTryFindWater> = Deserializer()
    }
}
