package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.lookup.TestableEntity

/**
 * Interact with other mobs.
 *
 * @property target The type of entity to interact with.
 * @property range  The range at which to interact.
 * @property chance The chance for interaction, between 0 and 1.
 */
data class EntityGoalInteract(
    val target: TestableEntity,
    val range: Double,
    val chance: Double
) : EntityGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalInteract> {
        override fun deserialize(config: Config): EntityGoalInteract? {
            if (!(config.has("target") && config.has("range") && config.has("chance"))) {
                return null
            }

            return EntityGoalInteract(
                target = Entities.lookup(config.getString("target")),
                range = config.getDouble("range"),
                chance = config.getDouble("chance")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("interact")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalInteract> = Deserializer()
    }
}
