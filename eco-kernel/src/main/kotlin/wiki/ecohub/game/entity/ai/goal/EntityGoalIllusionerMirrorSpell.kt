package wiki.ecohub.game.entity.ai.goal

import org.bukkit.NamespacedKey
import org.bukkit.entity.Illusioner
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.EntityGoal
import wiki.ecohub.game.entity.ai.EntityGoalDeserializer

/**
 * Allows an illusioner to perform the mirror spell.
 */
class EntityGoalIllusionerMirrorSpell : EntityGoal<Illusioner> {
    override fun equals(other: Any?): Boolean = other is EntityGoalIllusionerMirrorSpell

    override fun hashCode(): Int = 0

    override fun toString(): String = "EntityGoalIllusionerMirrorSpell[]"

    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : EntityGoalDeserializer<EntityGoalIllusionerMirrorSpell>(NamespacedKey.minecraft("illusioner_mirror_spell")) {
        override val description = "Allows an illusioner to perform the mirror spell."

        override fun create(config: Config): EntityGoalIllusionerMirrorSpell = EntityGoalIllusionerMirrorSpell()
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<EntityGoalIllusionerMirrorSpell> = Deserializer()
    }
}
