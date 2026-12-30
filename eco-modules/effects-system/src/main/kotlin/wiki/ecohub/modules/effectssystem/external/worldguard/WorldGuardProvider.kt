package wiki.ecohub.modules.effectssystem.external.worldguard

import wiki.ecohub.modules.effectssystem.external.worldguard.impl.ConditionInRegion
import wiki.ecohub.modules.effectssystem.external.worldguard.impl.ConditionWorldGuardFlag
import wiki.ecohub.modules.effectssystem.external.worldguard.impl.FilterRegion
import wiki.ecohub.modules.effectssystem.external.worldguard.impl.TriggerEnterRegion
import wiki.ecohub.modules.effectssystem.external.worldguard.impl.TriggerLeaveRegion
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the WorldGuard integration's triggers, filters and conditions.
 */
class WorldGuardProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerEnterRegion,
        TriggerLeaveRegion
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterRegion)

    override fun getConditions(): List<Condition<*>> = listOf(ConditionInRegion, ConditionWorldGuardFlag)
}
