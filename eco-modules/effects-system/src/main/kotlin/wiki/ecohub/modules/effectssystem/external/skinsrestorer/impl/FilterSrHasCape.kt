package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.hasCape
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the player's skin does (or does not) include a cape.
 *
 * Registered as the `sr_has_cape` filter. Reads the `sr_has_cape` key as the filter value.
 */
object FilterSrHasCape : Filter<NoCompileData, Boolean>("sr_has_cape") {
    override val description = "Matches when the player's skin does (or does not) include a cape."

    override val categories = setOf("player")

    override val valueType = ArgType.BOOLEAN

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Only reads the cape stored on the SkinsRestorer skin, so it does not see capes applied by other plugins.",
        "Passes automatically when there is no player in the trigger data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val player = data.player ?: return true

        val hasCape = player.lookupSkin().property?.hasCape() == true

        return value == hasCape
    }
}
