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
 * Interact with other mobs.
 *
 * @property target The type of entity to interact with.
 * @property range  The range at which to interact.
 * @property chance The chance for interaction, between 0 and 1.
 */
data class EntityGoalInteract(
    val target: TestableEntity,
    val range: Double,
    val chance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalInteract>(NamespacedKey.minecraft("interact")) {
        override val description = "Allows an entity to interact with other mobs."

        override val arguments = arguments {
            require(
                name = "target",
                message = "You must specify the target!",
                description = "The type of entity to interact with.",
                type = ArgType.ENTITY,
                example = "cow"
            )
            require(
                name = "range",
                message = "You must specify the range!",
                description = "The range at which to interact with other entities.",
                type = ArgType.DOUBLE,
                example = "5"
            )
            require(
                name = "chance",
                message = "You must specify the chance!",
                description = "The chance to interact, between 0 and 1.",
                type = ArgType.DOUBLE,
                example = "0.1"
            )
        }

        override fun create(config: Config): EntityGoalInteract {
            return EntityGoalInteract(
                target = Entities.lookup(config.getString("target")),
                range = config.getDouble("range"),
                chance = config.getDouble("chance")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalInteract> = Deserializer()
    }
}
