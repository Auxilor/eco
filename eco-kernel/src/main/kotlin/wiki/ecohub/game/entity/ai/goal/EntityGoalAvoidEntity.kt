package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer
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
    private class Deserializer : EntityGoalDeserializer<EntityGoalAvoidEntity>(NamespacedKey.minecraft("avoid_entity")) {
        override val description = "Makes an entity avoid other entities."

        override val arguments = arguments {
            require(
                name = "entity",
                message = "You must specify the entity!",
                description = "The entity to avoid.",
                type = ArgType.ENTITY,
                example = "ecomobs:steel_golem"
            )
            require(
                name = "distance",
                message = "You must specify the distance!",
                description = "The distance at which to start avoiding the entity.",
                type = ArgType.DOUBLE,
                example = "10"
            )
            require(
                name = "slowSpeed",
                message = "You must specify the slow speed!",
                description = "The speed at which to flee when the avoided entity is far away.",
                type = ArgType.DOUBLE,
                example = "0.8"
            )
            require(
                name = "fastSpeed",
                message = "You must specify the fast speed!",
                description = "The speed at which to flee when the avoided entity is close.",
                type = ArgType.DOUBLE,
                example = "2.0"
            )
        }

        override fun create(config: Config): EntityGoalAvoidEntity {
            val entity = Entities.lookup(config.getString("entity"))

            return EntityGoalAvoidEntity(
                entity,
                distance = config.getDouble("distance"),
                slowSpeed = config.getDouble("slowSpeed"),
                fastSpeed = config.getDouble("fastSpeed")
            )
        }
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
