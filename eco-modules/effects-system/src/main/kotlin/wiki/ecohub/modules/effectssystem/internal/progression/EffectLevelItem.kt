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
 * Grants XP to the triggered item's level system.
 *
 * Registered as the `level_item` effect. Reads `id` and `xp`.
 */
@Deprecated("Use give_item_level_xp instead")
@RequiresModule("progression")
object EffectLevelItem : Effect<NoCompileData>("level_item") {
    override val description = "Grants XP to the triggered item's level system."
    override val categories = setOf("inventory")

    override val isPermanent = false

    override val arguments = arguments {
        require(name = "id", message = "You must specify a valid level ID!", getter = Config::getString) {
            LevelTypes[it] != null
        }
        describe(
            "id",
            description = "The ID of the level type to grant XP for.",
            type = ArgType.STRING,
            example = "mining"
        )
        require(
            name = "xp",
            message = "You must specify the amount of xp to give!",
            description = "The amount of XP to grant to the item. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val level = LevelTypes[config.getFormattedString("id", data)] ?: return false

        val xp = config.getDoubleFromExpression("xp", data)
        item.levels.gainXP(level, xp, data.originalPlayer)

        return true
    }
}
