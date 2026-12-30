package wiki.ecohub.modules.effectssystem.external.lands

import wiki.ecohub.modules.effectssystem.external.lands.impl.ConditionHasLandsRole
import wiki.ecohub.modules.effectssystem.external.lands.impl.ConditionInOwnClaim
import wiki.ecohub.modules.effectssystem.external.lands.impl.ConditionInTrustedClaim
import wiki.ecohub.modules.effectssystem.external.lands.impl.ConditionLandsBalanceAbove
import wiki.ecohub.modules.effectssystem.external.lands.impl.ConditionLandsBalanceBelow
import wiki.ecohub.modules.effectssystem.external.lands.impl.ConditionLandsBalanceEqual
import wiki.ecohub.modules.effectssystem.external.lands.impl.EffectGiveLandsBalance
import wiki.ecohub.modules.effectssystem.external.lands.impl.EffectSetLandsBalance
import wiki.ecohub.modules.effectssystem.external.lands.impl.FilterAtWarWithVictim
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerClaim
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerEnterClaim
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerExitClaim
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerJoinLand
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerLandsBankDeposit
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerLandsBankWithdraw
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerLandsSpawnTeleport
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerLeaveLand
import wiki.ecohub.modules.effectssystem.external.lands.impl.TriggerUnclaim
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the Lands effects, triggers, filters and conditions.
 */
class LandsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectGiveLandsBalance,
        EffectSetLandsBalance
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerClaim,
        TriggerEnterClaim,
        TriggerJoinLand,
        TriggerLandsBankDeposit,
        TriggerLandsBankWithdraw,
        TriggerLandsSpawnTeleport,
        TriggerExitClaim,
        TriggerLeaveLand,
        TriggerUnclaim
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterAtWarWithVictim
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionHasLandsRole,
        ConditionInTrustedClaim,
        ConditionInOwnClaim,
        ConditionLandsBalanceAbove,
        ConditionLandsBalanceBelow,
        ConditionLandsBalanceEqual
    )
}
