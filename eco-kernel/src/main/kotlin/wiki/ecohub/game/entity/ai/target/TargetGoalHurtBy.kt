package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.lookup.TestableEntity

/**
 * Allows an entity to target whatever hurt it.
 *
 * @property blacklist The entities not to target when hurt by them.
 */
data class TargetGoalHurtBy(
    val blacklist: TestableEntity
) : TargetGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<TargetGoalHurtBy> {
        override fun deserialize(config: Config): TargetGoalHurtBy? {
            if (!config.has("blacklist")) {
                return null
            }

            return TargetGoalHurtBy(
                Entities.lookup(config.getString("blacklist"))
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("hurt_by")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalHurtBy> = Deserializer()
    }
}
