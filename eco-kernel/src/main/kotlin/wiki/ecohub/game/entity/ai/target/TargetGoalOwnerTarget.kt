package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Tameable
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.TargetGoalDeserializer

/**
 * Allows a tameable entity to target whatever its owner hurt.
 */
class TargetGoalOwnerTarget : TargetGoal<Tameable> {
    override fun equals(other: Any?): Boolean = other is TargetGoalOwnerTarget

    override fun hashCode(): Int = 0

    override fun toString(): String = "TargetGoalOwnerTarget[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalOwnerTarget>(NamespacedKey.minecraft("owner_target")) {
        override val description = "Makes a tameable entity target whatever its owner hurt."
        override val additionalInfo = listOf("Can only be applied to tameable mobs.")

        override fun create(config: Config): TargetGoalOwnerTarget = TargetGoalOwnerTarget()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalOwnerTarget> = Deserializer()
    }
}
