package wiki.ecohub.game.entity.ai.goal

import org.bukkit.entity.Illusioner
import wiki.ecohub.game.entity.ai.EcoEntityGoal

/**
 * Allows an illusioner to perform the mirror spell.
 */
data object EcoEntityGoalIllusionerMirrorSpell : EcoEntityGoal<Illusioner> {
    override val key: String
        get() = "minecraft:illusioner_mirror_spell"
}
