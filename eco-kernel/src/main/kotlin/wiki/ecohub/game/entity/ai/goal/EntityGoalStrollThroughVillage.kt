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
 * Allows the entity to create paths around the village.
 *
 * @property searchRange The search range.
 */
data class EntityGoalStrollThroughVillage(
    val searchRange: Int
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalStrollThroughVillage>(NamespacedKey.minecraft("stroll_through_village")) {
        override val description = "Allows an entity to stroll around a village."

        override val arguments = arguments {
            require(
                name = "searchRange",
                message = "You must specify the search range!",
                description = "The search range.",
                type = ArgType.INT,
                example = "16"
            )
        }

        override fun create(config: Config): EntityGoalStrollThroughVillage {
            return EntityGoalStrollThroughVillage(
                config.getInt("searchRange")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalStrollThroughVillage> = Deserializer()
    }
}
