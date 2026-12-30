package wiki.ecohub.modules.effectssystem.internal.progression

import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.modules.progression.level.LevelTypes
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.progression.item.levels
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Grants levels to the triggered item's level system, bypassing XP.
 *
 * Registered as the `give_item_level` effect. Reads `id` and `levels`.
 */
@RequiresModule("progression")
object EffectGiveItemLevel : Effect<NoCompileData>("give_item_level") {
    override val description = "Grants levels to the triggered item's level system, bypassing XP."
    override val categories = setOf("inventory")

    override val isPermanent = false

    override val arguments = arguments {
        require(name = "id", message = "You must specify a valid level ID!", getter = Config::getString) {
            LevelTypes[it] != null
        }
        describe(
            "id",
            description = "The ID of the level type to grant levels for.",
            type = ArgType.STRING
        )
        require(
            name = "levels",
            message = "You must specify the amount of levels to give!",
            description = "The amount of levels to grant to the item. Supports expressions. Negative values remove levels.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val level = LevelTypes[config.getFormattedString("id", data)] ?: return false

        val levels = config.getDoubleFromExpression("levels", data).toInt()
        item.levels.gainLevels(level, levels, data.originalPlayer)

        return true
    }
}
