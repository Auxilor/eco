package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.variant
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the player's skin uses one of the given model variants.
 *
 * Registered as the `sr_skin_variant` filter. Reads the `sr_skin_variant` key as the filter value.
 */
object FilterSrSkinVariant : Filter<NoCompileData, Collection<String>>("sr_skin_variant") {
    override val description = "Matches when the player's skin uses one of the given model variants."

    override val categories = setOf("player")

    override val valueType = ArgType.STRING_LIST

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Accepted values are CLASSIC and SLIM.",
        "Passes automatically when there is no player, or the player has no skin set."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val player = data.player ?: return true

        val lookup = player.lookupSkin()

        val variant = lookup.identifier?.skinVariant
            ?: lookup.property?.variant()
            ?: return true

        return value.containsIgnoreCase(variant.name)
    }
}
