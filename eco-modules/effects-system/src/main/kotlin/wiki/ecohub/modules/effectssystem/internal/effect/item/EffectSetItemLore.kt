package wiki.ecohub.modules.effectssystem.internal.effect.item

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.legacyLore
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the lore of the triggering item.
 *
 * Reads `lore`.
 */
object EffectSetItemLore : Effect<NoCompileData>("set_item_lore") {
    override val description = "Sets the lore of the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "lore",
            message = "You must specify the lore to set!",
            description = "The lines of lore to give the item. Supports placeholders.",
            type = ArgType.STRING_LIST,
            example = listOf("&7Forged by %player_name%", "&7Level %level%")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false

        item.legacyLore = config.getFormattedStrings("lore", data)

        return true
    }
}
