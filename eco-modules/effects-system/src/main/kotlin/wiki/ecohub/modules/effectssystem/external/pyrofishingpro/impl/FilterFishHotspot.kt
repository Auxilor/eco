package wiki.ecohub.modules.effectssystem.external.pyrofishingpro.impl

import me.arsmagica.API.PyroFishCatchEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `pyro_fish_hotspot`.
 *
 * Matches when the fishing catch is (or is not) from a hotspot.
 * Reads the `pyro_fish_hotspot` filter value.
 */
object FilterFishHotspot : Filter<NoCompileData, Boolean>("pyro_fish_hotspot") {
    override val description = "Matches when the fishing catch is (or is not) from a hotspot."
    override val categories = setOf("player")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when the event is not a PyroFishingPro catch event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val event = data.event as? PyroFishCatchEvent ?: return true
        return value == event.isHotspot
    }
}
