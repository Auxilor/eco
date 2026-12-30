package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows entities to make close combat melee attacks.
 *
 * @property speed            The speed at which to attack the target.
 * @property pauseWhenMobIdle If the entity should pause attacking when the target is idle.
 */
data class EntityGoalMeleeAttack(
    val speed: Double,
    val pauseWhenMobIdle: Boolean
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalMeleeAttack> {
        override fun deserialize(config: Config): EntityGoalMeleeAttack? {
            if (!(config.has("speed") && config.has("pauseWhenMobIdle"))) {
                return null
            }

            return EntityGoalMeleeAttack(
                config.getDouble("speed"),
                config.getBool("pauseWhenMobIdle")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("melee_attack")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalMeleeAttack> = Deserializer()
    }
}
