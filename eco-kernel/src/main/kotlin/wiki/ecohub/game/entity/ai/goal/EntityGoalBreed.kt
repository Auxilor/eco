package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Animals
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Allows animals to breed.
 *
 * @property speed The speed at which to move to a partner.
 */
data class EntityGoalBreed(
    val speed: Double
) : EntityGoal<Animals> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalBreed>(NamespacedKey.minecraft("breed")) {
        override val description = "Allows an animal to breed."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move to a partner.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
        }

        override fun create(config: Config): EntityGoalBreed {
            return EntityGoalBreed(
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
        val DESERIALIZER: KeyedDeserializer<EntityGoalBreed> = Deserializer()
    }
}
