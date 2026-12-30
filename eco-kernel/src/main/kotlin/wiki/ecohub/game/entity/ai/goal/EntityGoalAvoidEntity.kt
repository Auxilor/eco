package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.lookup.TestableEntity

/**
 * Avoid entities.
 *
 * @property entity    The entity type to avoid.
 * @property distance  The distance at which to start avoiding the entity.
 * @property slowSpeed The slow movement speed.
 * @property fastSpeed The fast movement speed.
 */
data class EntityGoalAvoidEntity(
    val entity: TestableEntity,
    val distance: Double,
    val slowSpeed: Double,
    val fastSpeed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalAvoidEntity> {
        override fun deserialize(config: Config): EntityGoalAvoidEntity? {
            if (listOf("entity", "distance", "slowSpeed", "fastSpeed").any { !config.has(it) }) {
                return null
            }

            val entity = Entities.lookup(config.getString("entity"))

            return EntityGoalAvoidEntity(
                entity,
                distance = config.getDouble("distance"),
                slowSpeed = config.getDouble("slowSpeed"),
                fastSpeed = config.getDouble("fastSpeed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("avoid_entity")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalAvoidEntity> = Deserializer()
    }
}
