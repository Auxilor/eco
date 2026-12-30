package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Cat
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows a cat to sit on a block, such as a bed, a chest, or a lit furnace.
 *
 * @property speed The speed at which to move to the block.
 */
data class EntityGoalCatSitOnBed(
    val speed: Double
) : EntityGoal<Cat> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalCatSitOnBed> {
        override fun deserialize(config: Config): EntityGoalCatSitOnBed? {
            if (!config.has("speed")) {
                return null
            }

            return EntityGoalCatSitOnBed(
                config.getDouble("speed")
            )
        }

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("cat_sit_on_bed")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalCatSitOnBed> = Deserializer()
    }
}
