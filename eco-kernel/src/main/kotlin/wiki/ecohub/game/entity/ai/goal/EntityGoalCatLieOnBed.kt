package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Cat
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Allows a cat to lie on a bed.
 *
 * @property speed The speed at which to move to the bed.
 * @property range The range at which to search for beds.
 */
data class EntityGoalCatLieOnBed(
    val speed: Double,
    val range: Int
) : EntityGoal<Cat> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalCatLieOnBed>(NamespacedKey.minecraft("cat_lie_on_bed")) {
        override val description = "Allows a cat to lie on a bed."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move to the bed.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
            require(
                name = "range",
                message = "You must specify the range!",
                description = "The range at which to search for beds.",
                type = ArgType.INT,
                example = "10"
            )
        }

        override fun create(config: Config): EntityGoalCatLieOnBed {
            return EntityGoalCatLieOnBed(
                config.getDouble("speed"),
                config.getInt("range")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalCatLieOnBed> = Deserializer()
    }
}
