package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Wolf
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Allows a wolf to beg.
 *
 * @property distance The distance at which to beg from.
 */
data class EntityGoalWolfBeg(
    val distance: Double
) : EntityGoal<Wolf> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalWolfBeg>(NamespacedKey.minecraft("wolf_beg")) {
        override val description = "Makes a wolf beg at nearby players holding food it wants."

        override val arguments = arguments {
            require(
                name = "distance",
                message = "You must specify the distance!",
                description = "The distance at which to beg at players.",
                type = ArgType.DOUBLE,
                example = "8"
            )
        }

        override fun create(config: Config): EntityGoalWolfBeg {
            return EntityGoalWolfBeg(
                config.getDouble("distance")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalWolfBeg> = Deserializer()
    }
}
