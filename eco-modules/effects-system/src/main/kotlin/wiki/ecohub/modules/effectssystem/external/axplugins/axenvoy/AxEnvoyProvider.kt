package wiki.ecohub.modules.effectssystem.external.axplugins.axenvoy

import wiki.ecohub.modules.effectssystem.external.axplugins.axenvoy.impl.FilterEnvoyType
import wiki.ecohub.modules.effectssystem.external.axplugins.axenvoy.impl.TriggerCollectEnvoy
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the AxEnvoy integration's triggers and filters.
 */
class AxEnvoyProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(TriggerCollectEnvoy)

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterEnvoyType)
}
