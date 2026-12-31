package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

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
    private class Deserializer : EntityGoalDeserializer<EntityGoalMeleeAttack>(NamespacedKey.minecraft("melee_attack")) {
        override val description = "Allows an entity to make close combat melee attacks."

        override val arguments = arguments {
            require(
                name = "speed",
                message = "You must specify the speed!",
                description = "The speed at which to attack the target.",
                type = ArgType.DOUBLE,
                example = "1.6"
            )
            require(
                name = "pauseWhenMobIdle",
                message = "You must specify if the entity should pause attacking when the target is idle!",
                description = "If the entity should pause attacking when the target is idle.",
                type = ArgType.BOOLEAN,
                example = "true"
            )
        }

        override fun create(config: Config): EntityGoalMeleeAttack {
            return EntityGoalMeleeAttack(
                config.getDouble("speed"),
                config.getBool("pauseWhenMobIdle")
            )
        }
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
