package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Tameable
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.TargetGoalDeserializer

/**
 * Allows a tameable entity to target whatever hurt its owner.
 */
class TargetGoalOwnerHurtBy : TargetGoal<Tameable> {
    override fun equals(other: Any?): Boolean = other is TargetGoalOwnerHurtBy

    override fun hashCode(): Int = 0

    override fun toString(): String = "TargetGoalOwnerHurtBy[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalOwnerHurtBy>(NamespacedKey.minecraft("owner_hurt_by")) {
        override val description = "Makes a tameable entity target whatever hurt its owner."
        override val additionalInfo = listOf("Can only be applied to tameable mobs.")

        override fun create(config: Config): TargetGoalOwnerHurtBy = TargetGoalOwnerHurtBy()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalOwnerHurtBy> = Deserializer()
    }
}
