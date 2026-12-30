package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Illusioner
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an illusioner to perform the blindness spell.
 */
data object EcoEntityGoalIllusionerBlindnessSpell : EcoEntityGoal<Illusioner> {
    override val key: String
        get() = "minecraft:illusioner_blindness_spell"
}
