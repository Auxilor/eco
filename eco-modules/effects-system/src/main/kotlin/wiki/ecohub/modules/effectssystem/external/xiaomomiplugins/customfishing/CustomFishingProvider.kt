package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing

import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing.impl.FilterCustomFishType
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing.impl.TriggerCatchFish
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing.impl.TriggerCatchFishFail
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the CustomFishing integration's triggers and filters.
 */
class CustomFishingProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerCatchFish,
        TriggerCatchFishFail
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterCustomFishType)
}
