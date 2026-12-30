package wiki.ecohub.modules.effectssystem.internal.progression

import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.modules.progression.level.LevelTypes
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.progression.item.levels
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sets the triggered item's level directly, rather than granting XP towards it.
 *
 * Registered as the `set_item_level` effect. Reads `id` and `level`.
 */
@RequiresModule("progression")
object EffectSetItemLevel : Effect<NoCompileData>("set_item_level") {
    override val description = "Sets the triggered item's level directly, rather than granting XP towards it."
    override val categories = setOf("inventory")

    override val isPermanent = false

    override val arguments = arguments {
        require(name = "id", message = "You must specify a valid level ID!", getter = Config::getString) {
            LevelTypes[it] != null
        }
        describe(
            "id",
            description = "The ID of the level type to set.",
            type = ArgType.STRING,
            example = "mining"
        )
        require(
            name = "level",
            message = "You must specify the level to set!",
            description = "The level to set the item to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% + 1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        val level = LevelTypes[config.getFormattedString("id", data)] ?: return false

        val newLevel = config.getIntFromExpression("level", data)
        item.levels.setLevel(level, newLevel, data.originalPlayer)

        return true
    }
}
