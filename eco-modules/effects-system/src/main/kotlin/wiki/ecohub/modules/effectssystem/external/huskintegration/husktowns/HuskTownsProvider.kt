package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns

import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.ConditionHasTown
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.ConditionHasTownRole
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.ConditionInAnyClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.ConditionInOwnClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.FilterTownName
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.FilterTownRole
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerChangeTownRole
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerCreateTown
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerDisbandTown
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerEnterClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerExitClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerJoinTown
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerLeaveTown
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl.TriggerUnclaim
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the HuskTowns triggers, filters and conditions.
 */
class HuskTownsProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerChangeTownRole,
        TriggerClaim,
        TriggerCreateTown,
        TriggerDisbandTown,
        TriggerEnterClaim,
        TriggerJoinTown,
        TriggerLeaveTown,
        TriggerExitClaim,
        TriggerUnclaim
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterTownRole,
        FilterTownName
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionHasTownRole,
        ConditionHasTown,
        ConditionInOwnClaim,
        ConditionInAnyClaim
    )
}
