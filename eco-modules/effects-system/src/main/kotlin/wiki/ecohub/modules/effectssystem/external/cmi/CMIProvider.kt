package wiki.ecohub.modules.effectssystem.external.cmi

import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiBalanceAbove
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiHasRank
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiIsAfk
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiIsGod
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiIsJailed
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiIsMuted
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiIsVanished
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiKitAvailable
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiPlaytimeAbove
import wiki.ecohub.modules.effectssystem.external.cmi.impl.ConditionCmiStatisticAbove
import wiki.ecohub.modules.effectssystem.external.cmi.impl.EffectCmiGiveBalance
import wiki.ecohub.modules.effectssystem.external.cmi.impl.EffectCmiGiveKit
import wiki.ecohub.modules.effectssystem.external.cmi.impl.EffectCmiSetBalance
import wiki.ecohub.modules.effectssystem.external.cmi.impl.EffectCmiTakeBalance
import wiki.ecohub.modules.effectssystem.external.cmi.impl.EffectCmiTeleportToWarp
import wiki.ecohub.modules.effectssystem.external.cmi.impl.FilterCmiKit
import wiki.ecohub.modules.effectssystem.external.cmi.impl.FilterCmiPortal
import wiki.ecohub.modules.effectssystem.external.cmi.impl.FilterCmiSellType
import wiki.ecohub.modules.effectssystem.external.cmi.impl.FilterCmiWarp
import wiki.ecohub.modules.effectssystem.external.cmi.impl.MutatorCmiLocationToHome
import wiki.ecohub.modules.effectssystem.external.cmi.impl.MutatorCmiLocationToWarp
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiAfkEnter
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiAfkLeave
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiBalanceChange
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiChequeCreate
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiChequeUse
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiHomeCreate
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiHomeRemove
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiJail
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiKitAcquire
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiNicknameChange
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiPortalUse
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiSellItems
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiSit
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiTeleportRequest
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiUnjail
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiUnvanish
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiVanish
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiWarn
import wiki.ecohub.modules.effectssystem.external.cmi.impl.TriggerCmiWarpUse
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the CMI effects, triggers, filters, conditions and mutators.
 */
class CMIProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectCmiGiveBalance,
        EffectCmiTakeBalance,
        EffectCmiSetBalance,
        EffectCmiGiveKit,
        EffectCmiTeleportToWarp
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerCmiBalanceChange,
        TriggerCmiChequeCreate,
        TriggerCmiChequeUse,
        TriggerCmiSellItems,
        TriggerCmiAfkEnter,
        TriggerCmiAfkLeave,
        TriggerCmiVanish,
        TriggerCmiUnvanish,
        TriggerCmiJail,
        TriggerCmiUnjail,
        TriggerCmiNicknameChange,
        TriggerCmiWarn,
        TriggerCmiSit,
        TriggerCmiHomeCreate,
        TriggerCmiHomeRemove,
        TriggerCmiWarpUse,
        TriggerCmiPortalUse,
        TriggerCmiTeleportRequest,
        TriggerCmiKitAcquire
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterCmiWarp,
        FilterCmiPortal,
        FilterCmiKit,
        FilterCmiSellType
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionCmiIsAfk,
        ConditionCmiIsVanished,
        ConditionCmiIsJailed,
        ConditionCmiIsMuted,
        ConditionCmiIsGod,
        ConditionCmiHasRank,
        ConditionCmiPlaytimeAbove,
        ConditionCmiBalanceAbove,
        ConditionCmiKitAvailable,
        ConditionCmiStatisticAbove
    )

    override fun getMutators(): List<Mutator<*>> = listOf(
        MutatorCmiLocationToWarp,
        MutatorCmiLocationToHome
    )
}
