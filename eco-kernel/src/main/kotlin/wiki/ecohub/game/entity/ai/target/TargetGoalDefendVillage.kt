package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.IronGolem
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.TargetGoalDeserializer

/**
 * Allows an iron golem to defend a village by targeting entities that have attacked its villagers.
 */
class TargetGoalDefendVillage : TargetGoal<IronGolem> {
    override fun equals(other: Any?): Boolean = other is TargetGoalDefendVillage

    override fun hashCode(): Int = 0

    override fun toString(): String = "TargetGoalDefendVillage[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalDefendVillage>(NamespacedKey.minecraft("defend_village")) {
        override val description = "Makes an iron golem defend a village by targeting entities that have attacked its villagers."

        override fun create(config: Config): TargetGoalDefendVillage = TargetGoalDefendVillage()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalDefendVillage> = Deserializer()
    }
}
