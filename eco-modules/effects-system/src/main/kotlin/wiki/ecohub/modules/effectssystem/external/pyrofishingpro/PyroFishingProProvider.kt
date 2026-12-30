package wiki.ecohub.modules.effectssystem.external.pyrofishingpro

import wiki.ecohub.modules.effectssystem.external.pyrofishingpro.impl.FilterFishHotspot
import wiki.ecohub.modules.effectssystem.external.pyrofishingpro.impl.FilterFishTier
import wiki.ecohub.modules.effectssystem.external.pyrofishingpro.impl.TriggerCatchFish
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the PyroFishingPro integration's triggers and filters.
 */
class PyroFishingProProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(TriggerCatchFish)

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterFishTier,
        FilterFishHotspot
    )
}
