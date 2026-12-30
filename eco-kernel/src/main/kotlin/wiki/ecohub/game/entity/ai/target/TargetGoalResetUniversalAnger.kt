package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.TargetGoal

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
    private class Deserializer : KeyedDeserializer<TargetGoalResetUniversalAnger> {
        override fun deserialize(config: Config): TargetGoalResetUniversalAnger? {
            if (!config.has("triggerOthers")) {
                return null
            }

            return TargetGoalResetUniversalAnger(
                config.getBool("triggerOthers")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("reset_universal_anger")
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
