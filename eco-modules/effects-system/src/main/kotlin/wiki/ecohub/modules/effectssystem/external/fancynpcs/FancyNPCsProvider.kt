package wiki.ecohub.modules.effectssystem.external.fancynpcs

import wiki.ecohub.modules.effectssystem.external.fancynpcs.impl.FilterNPC
import wiki.ecohub.modules.effectssystem.external.fancynpcs.impl.TriggerLeftClickNPC
import wiki.ecohub.modules.effectssystem.external.fancynpcs.impl.TriggerRightClickNPC
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the FancyNPCs integration's triggers and filters.
 */
class FancyNPCsProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerLeftClickNPC,
        TriggerRightClickNPC
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterNPC)
}
