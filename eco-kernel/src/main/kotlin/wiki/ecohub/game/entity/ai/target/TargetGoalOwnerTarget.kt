package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Tameable
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.TargetGoal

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
    private class Deserializer : KeyedDeserializer<TargetGoalOwnerTarget> {
        override fun deserialize(config: Config): TargetGoalOwnerTarget = TargetGoalOwnerTarget()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("owner_target")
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
