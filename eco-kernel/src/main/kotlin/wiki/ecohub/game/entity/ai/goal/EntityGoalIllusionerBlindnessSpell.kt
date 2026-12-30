package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Illusioner
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal

/**
 * Allows an illusioner to perform the blindness spell.
 */
class EntityGoalIllusionerBlindnessSpell : EntityGoal<Illusioner> {
    override fun equals(other: Any?): Boolean = other is EntityGoalIllusionerBlindnessSpell

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalIllusionerBlindnessSpell[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : KeyedDeserializer<EntityGoalIllusionerBlindnessSpell> {
        override fun deserialize(config: Config): EntityGoalIllusionerBlindnessSpell = EntityGoalIllusionerBlindnessSpell()

        override fun getKey(): NamespacedKey = NamespacedKey.minecraft("illusioner_blindness_spell")
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalIllusionerBlindnessSpell> = Deserializer()
    }
}
