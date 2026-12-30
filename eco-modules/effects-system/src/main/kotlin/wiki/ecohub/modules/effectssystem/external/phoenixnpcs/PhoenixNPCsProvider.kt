package wiki.ecohub.modules.effectssystem.external.phoenixnpcs

import wiki.ecohub.modules.effectssystem.external.phoenixnpcs.impl.FilterPhoenixNPC
import wiki.ecohub.modules.effectssystem.external.phoenixnpcs.impl.TriggerLeftClickPhoenixNPC
import wiki.ecohub.modules.effectssystem.external.phoenixnpcs.impl.TriggerRightClickPhoenixNPC
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the PhoenixNPCs integration's triggers and filters.
 */
class PhoenixNPCsProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerLeftClickPhoenixNPC,
        TriggerRightClickPhoenixNPC
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterPhoenixNPC)
}
