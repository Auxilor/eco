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
 * Allows an entity to navigate and search for a nearby village.
 *
 * @property speed      The speed at which to move back to the village.
 * @property canDespawn If the entity can despawn.
 */
data class EntityGoalMoveBackToVillage(
    val speed: Double,
    val canDespawn: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalMoveBackToVillage>(NamespacedKey.minecraft("move_back_to_village")) {
        override val description = "Allows an entity to navigate and search for a nearby village."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move back to the village.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
            require(
                name = "canDespawn",
                message = "You must specify if the entity can despawn!",
                description = "If the entity can despawn.",
                type = ArgType.BOOLEAN,
                example = "false"
            )
        }

        override fun create(config: Config): EntityGoalMoveBackToVillage {
            return EntityGoalMoveBackToVillage(
                config.getDouble("speed"),
                config.getBool("canDespawn")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMoveBackToVillage> = Deserializer()
    }
}
