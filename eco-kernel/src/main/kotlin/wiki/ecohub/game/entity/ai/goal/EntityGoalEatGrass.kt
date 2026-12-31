package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Allows an entity to eat the ground.
 */
class EntityGoalEatGrass : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalEatGrass

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalEatGrass[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalEatGrass>(NamespacedKey.minecraft("eat_grass")) {
        override val description = "Allows an entity to eat grass."

        override fun create(config: Config): EntityGoalEatGrass = EntityGoalEatGrass()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalEatGrass> = Deserializer()
    }
}
