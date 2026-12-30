package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Cat
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows a cat to lie on a bed.
 *
 * @property speed The speed at which to move to the bed.
 * @property range The range at which to search for beds.
 */
data class EntityGoalCatLieOnBed(
    val speed: Double,
    val range: Int
) : EntityGoal<Cat> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalCatLieOnBed> {
        override fun deserialize(config: Config): EntityGoalCatLieOnBed? {
            if (!(config.has("speed") && config.has("range"))) {
                return null
            }

            return EntityGoalCatLieOnBed(
                config.getDouble("speed"),
                config.getInt("range")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("cat_lie_on_bed")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalCatLieOnBed> = Deserializer()
    }
}
