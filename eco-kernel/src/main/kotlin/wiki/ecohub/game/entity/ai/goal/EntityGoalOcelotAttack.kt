package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Attack like an ocelot.
 */
class EntityGoalOcelotAttack : EntityGoal<Mob> {
    override fun equals(other: Any?): Boolean = other is EntityGoalOcelotAttack

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalOcelotAttack[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalOcelotAttack> {
        override fun deserialize(config: Config): EntityGoalOcelotAttack = EntityGoalOcelotAttack()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("ocelot_attack")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalOcelotAttack> = Deserializer()
    }
}
