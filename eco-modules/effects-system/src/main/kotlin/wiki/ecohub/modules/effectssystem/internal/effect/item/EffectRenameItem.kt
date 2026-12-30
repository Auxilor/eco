package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.legacyDisplayName
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the display name of the triggering item.
 *
 * Reads `name`.
 */
object EffectRenameItem : Effect<NoCompileData>("rename_item") {
    override val description = "Sets the display name of the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "name",
            message = "You must specify the name to set!",
            description = "The display name to give the item. Supports placeholders.",
            type = ArgType.STRING,
            example = "&6%player_name%'s Sword"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        item.legacyDisplayName = config.getFormattedString("name", data)

        return true
    }
}
