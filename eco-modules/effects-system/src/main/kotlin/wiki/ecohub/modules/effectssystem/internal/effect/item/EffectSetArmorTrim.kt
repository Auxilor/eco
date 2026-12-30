package wiki.ecohub.modules.effectssystem.internal.effect.item

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.armorTrim
import wiki.ecohub.game.item.component.armorTrimOrNull
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Applies an armor trim with the specified pattern and material to the triggering item.
 *
 * Reads `pattern` and `material`.
 */
object EffectSetArmorTrim : Effect<NoCompileData>("set_armor_trim") {
    override val description = "Applies an armor trim with the specified pattern and material to the triggering item."
    override val categories = setOf("inventory")

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val arguments = arguments {
        require(name = "pattern", message = "You must specify a valid trim pattern!", getter = Config::getString) { element ->
            @Suppress("DEPRECATION")
            Registry.TRIM_PATTERN.get(NamespacedKey.minecraft(element)) != null
        }
        describe(
            "pattern",
            description = "The trim pattern to apply, e.g. 'sentry' or 'dune'.",
            type = ArgType.STRING,
            example = "sentry"
        )
        require(name = "material", message = "You must specify a valid trim material!", getter = Config::getString) { element ->
            @Suppress("DEPRECATION")
            Registry.TRIM_MATERIAL.get(NamespacedKey.minecraft(element)) != null
        }
        describe(
            "material",
            description = "The trim material to apply, e.g. 'gold' or 'diamond'.",
            type = ArgType.STRING,
            example = "diamond"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val item = data.foundItem ?: return false
        item.armorTrim = armorTrimOrNull(
            material = NamespacedKey.minecraft(config.getFormattedString("material", data)).toString(),
            pattern = NamespacedKey.minecraft(config.getFormattedString("pattern", data)).toString()
        ) ?: return false

        return true
    }
}
