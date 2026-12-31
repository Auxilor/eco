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
 * Allows an entity to look at the player by rotating the head bone pose within a set limit.
 *
 * @property range  The range at which to look at the player.
 * @property chance The chance to look at the player, between 0 and 1.
 */
data class EntityGoalLookAtPlayer(
    val range: Double,
    val chance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalLookAtPlayer>(NamespacedKey.minecraft("look_at_player")) {
        override val description = "Allows an entity to look at nearby players."

        override val arguments = arguments {
            require(
                name = "range",
                message = "You must specify the range!",
                description = "The range at which to look at a player.",
                type = ArgType.DOUBLE,
                example = "5.6"
            )
            require(
                name = "chance",
                message = "You must specify the chance!",
                description = "The chance to look at the player, between 0 and 1.",
                type = ArgType.DOUBLE,
                example = "0.01"
            )
        }

        override fun create(config: Config): EntityGoalLookAtPlayer {
            return EntityGoalLookAtPlayer(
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
        val DESERIALIZER: KeyedDeserializer<EntityGoalLookAtPlayer> = Deserializer()
    }
}
