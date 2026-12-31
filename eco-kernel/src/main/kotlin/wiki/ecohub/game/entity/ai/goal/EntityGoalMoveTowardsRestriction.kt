package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Move towards restriction.
 *
 * @property speed The speed at which to move towards the restriction.
 */
data class EntityGoalMoveTowardsRestriction(
    val speed: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalMoveTowardsRestriction>(NamespacedKey.minecraft("move_towards_restriction")) {
        override val description = "Makes an entity move back towards the area it is restricted to."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move towards the restriction.",
                type = ArgType.DOUBLE,
                example = "1.3"
            )
        }

        override fun create(config: Config): EntityGoalMoveTowardsRestriction {
            return EntityGoalMoveTowardsRestriction(
                config.getDouble("speed")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveTowardsRestriction> = Deserializer()
    }
}
