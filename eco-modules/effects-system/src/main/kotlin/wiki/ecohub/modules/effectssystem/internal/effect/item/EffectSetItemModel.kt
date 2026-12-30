package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.NamespacedKey
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the item model of the triggering item, keeping its material and meta.
 *
 * Reads `model`.
 */
object EffectSetItemModel : Effect<NoCompileData>("set_item_model") {
    override val description = "Sets the item model of the triggering item, keeping its material and meta."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "model",
            message = "You must specify the item model!",
            description = "The item model to apply, as a namespaced ID. The namespace defaults to minecraft.",
            type = ArgType.STRING,
            example = "minecraft:stone_pickaxe"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem
        val meta = item?.itemMeta
        val model = NamespacedKey.fromString(config.getFormattedString("model", data).lowercase())

        if (!Prerequisite.hasVersion(major = 1, minor = 21, patch = 2).isMet) {
            return false
        }

        if (item == null || meta == null || model == null) {
            return false
        }

        meta.itemModel = model
        item.itemMeta = meta

        return true
    }
}
