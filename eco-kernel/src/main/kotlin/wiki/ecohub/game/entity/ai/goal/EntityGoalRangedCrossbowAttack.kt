package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Monster
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Ranged attack.
 *
 * Only supports monsters that have crossbow attacks.
 *
 * @property speed The speed.
 * @property range The max range at which to attack.
 */
data class EntityGoalRangedCrossbowAttack(
    val speed: Double,
    val range: Double
) : EntityGoal<Monster> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalRangedCrossbowAttack>(NamespacedKey.minecraft("ranged_crossbow_attack")) {
        override val description = "Allows an entity to perform ranged crossbow attacks."
        override val additionalInfo = listOf("Can only be applied to monsters that have crossbow attacks.")

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to move while attacking.",
                type = ArgType.DOUBLE,
                example = "1.3"
            )
            require(
                name = "range",
                message = "You must specify the range!",
                description = "The maximum range at which to attack.",
                type = ArgType.DOUBLE,
                example = "25"
            )
        }

        override fun create(config: Config): EntityGoalRangedCrossbowAttack {
            return EntityGoalRangedCrossbowAttack(
                speed = config.getDouble("speed"),
                range = config.getDouble("range")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalRangedCrossbowAttack> = Deserializer()
    }
}
