package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.TargetGoalDeserializer

/**
 * Resets the entity's universal anger, making it forget its current target.
 *
 * Can only be applied to neutral mobs.
 *
 * @property triggerOthers If nearby mobs of the same type should have their anger reset too.
 */
data class TargetGoalResetUniversalAnger(
    val triggerOthers: Boolean
) : TargetGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalResetUniversalAnger>(NamespacedKey.minecraft("reset_universal_anger")) {
        override val description = "Resets the entity's universal anger, making it forget its current target."
        override val additionalInfo = listOf("Can only be applied to neutral mobs.")

        override val arguments = arguments {
            require(
                name = "triggerOthers",
                message = "You must specify if nearby mobs of the same type should have their anger reset too!",
                description = "If nearby mobs of the same type should have their anger reset too.",
                type = ArgType.BOOLEAN,
                example = "false"
            )
        }

        override fun create(config: Config): TargetGoalResetUniversalAnger {
            return TargetGoalResetUniversalAnger(
                config.getBool("triggerOthers")
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalResetUniversalAnger> = Deserializer()
    }
}
