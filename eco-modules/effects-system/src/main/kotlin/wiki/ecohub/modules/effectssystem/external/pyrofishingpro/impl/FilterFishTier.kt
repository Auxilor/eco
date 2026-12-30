package wiki.ecohub.modules.effectssystem.external.pyrofishingpro.impl

import me.arsmagica.API.PyroFishCatchEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `pyro_fish_tier`.
 *
 * Matches when the caught fish tier matches one of the given tier names.
 * Reads the `pyro_fish_tier` filter value.
 */
object FilterFishTier : Filter<NoCompileData, Collection<String>>("pyro_fish_tier") {
    override val description = "Matches when the caught fish tier matches one of the given tier names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? PyroFishCatchEvent ?: return false
        return value.any { it.equals(event.tier, ignoreCase = true) }
    }
}
