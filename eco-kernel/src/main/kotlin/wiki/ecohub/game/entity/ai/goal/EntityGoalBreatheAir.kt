package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Breathe air.
 */
class EntityGoalBreatheAir : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalBreatheAir

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalBreatheAir[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalBreatheAir>(NamespacedKey.minecraft("breathe_air")) {
        override val description = "Allows an entity to breathe air."

        override fun create(config: Config): EntityGoalBreatheAir = EntityGoalBreatheAir()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalBreatheAir> = Deserializer()
    }
}
