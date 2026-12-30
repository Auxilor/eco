package wiki.ecohub.modules.effectssystem.internal.effect.drop

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Cancels item drops from the triggering event. If on_drops is specified, only those items are
 * removed.
 *
 * Reads `on_drops`.
 */
object EffectCancelDrops : Effect<NoCompileData>("cancel_drops") {
    override val description = "Cancels item drops from the triggering event. If on_drops is specified, only those items are removed."
    override val categories = setOf("inventory", "world")
    override val additionalInfo = listOf("Requires a drop trigger: block_item_drop, entity_item_drop, catch_fish, & shear")

    override val parameters = setOf(
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        optional(
            "on_drops",
            description = "If specified, only drops matching these item types are cancelled. If omitted, all drops are cancelled.",
            type = ArgType.ITEM_LIST
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? EditableDropEvent ?: return false

        val onDrops = config.getFormattedStrings("on_drops", data).map { Items.lookup(it) }

        if (onDrops.isEmpty()) {
            event.drops.clear()
        } else {
            event.drops.removeIf { stack -> onDrops.any { it.matches(stack) } }
        }

        return true
    }
}
