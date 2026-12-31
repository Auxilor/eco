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
 * Allows a cat to sit on a block, such as a bed, a chest, or a lit furnace.
 *
 * @property speed The speed at which to move to the block.
 */
data class EntityGoalCatSitOnBed(
    val speed: Double
) : EntityGoal<Cat> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalCatSitOnBed>(NamespacedKey.minecraft("cat_sit_on_bed")) {
        override val description = "Allows a cat to sit on a block, such as a bed, a chest, or a lit furnace."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move to the block.",
                type = ArgType.DOUBLE,
                example = "1.2"
            )
        }

        override fun create(config: Config): EntityGoalCatSitOnBed {
            return EntityGoalCatSitOnBed(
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
        val DESERIALIZER: KeyedDeserializer<EntityGoalCatSitOnBed> = Deserializer()
    }
}
