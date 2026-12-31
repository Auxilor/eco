package wiki.ecohub.modules.effectssystem.external.phantomdungeons

import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.ConditionPdHasBooster
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.ConditionPdHasCurrency
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.ConditionPdHasEnchantLevel
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.ConditionPdLevelAbove
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.ConditionPdSwordTierAbove
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdCurrencyMultiplier
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdGiveBooster
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdGiveCurrency
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdGiveLevels
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdSetCurrency
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdSetEnchantLevel
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.EffectPdTakeCurrency
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.TriggerPdEnterZone
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.TriggerPdGainCurrency
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.TriggerPdLevelUp
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl.TriggerPdUpgradeSword
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the effects, triggers and conditions of the PhantomDungeons integration.
 */
class PhantomDungeonsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectPdCurrencyMultiplier,
        EffectPdGiveBooster,
        EffectPdGiveCurrency,
        EffectPdGiveLevels,
        EffectPdSetCurrency,
        EffectPdSetEnchantLevel,
        EffectPdTakeCurrency
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerPdEnterZone,
        TriggerPdGainCurrency,
        TriggerPdLevelUp,
        TriggerPdUpgradeSword
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionPdHasBooster,
        ConditionPdHasCurrency,
        ConditionPdHasEnchantLevel,
        ConditionPdLevelAbove,
        ConditionPdSwordTierAbove
    )
}
