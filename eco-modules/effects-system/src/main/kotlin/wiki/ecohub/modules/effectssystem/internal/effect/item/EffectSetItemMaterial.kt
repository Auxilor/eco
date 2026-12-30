package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.Material
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Changes the material of the triggering item, keeping its enchantments, name, lore and data.
 *
 * Reads `material`.
 */
object EffectSetItemMaterial : Effect<NoCompileData>("set_item_material") {
    override val description = "Changes the material of the triggering item, keeping its enchantments, name, lore and data."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(
            name = "material",
            message = "You must specify the material!",
            description = "The material to change the item to. Must be an item, not air or a block-only material.",
            type = ArgType.STRING,
            example = "stone_pickaxe"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem
        val material = Material.matchMaterial(config.getFormattedString("material", data).lowercase())
            ?.takeIf { it.isItem && !it.isAir }

        if (item == null || material == null || item.type.isAir) {
            return false
        }

        item.type = material

        return true
    }
}
