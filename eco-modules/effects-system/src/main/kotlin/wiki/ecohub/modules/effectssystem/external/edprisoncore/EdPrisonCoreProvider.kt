package wiki.ecohub.modules.effectssystem.external.edprisoncore

import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.ConditionHasEdPrisonCurrency
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.ConditionHasEdPrisonRobot
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.ConditionInEdPrisonGang
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.EffectEdPrisonEconomyMultiplier
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.EffectGiveEdPrisonEconomy
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.EffectGiveEdPrisonPouch
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.EffectSetEdPrisonEconomy
import wiki.ecohub.modules.effectssystem.external.edprisoncore.impl.EffectUpdateEdPrisonPickaxe
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the EdPrisonCore integration's effects and conditions.
 */
class EdPrisonCoreProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectGiveEdPrisonEconomy,
        EffectGiveEdPrisonPouch,
        EffectEdPrisonEconomyMultiplier,
        EffectSetEdPrisonEconomy,
        EffectUpdateEdPrisonPickaxe
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionHasEdPrisonCurrency,
        ConditionHasEdPrisonRobot,
        ConditionInEdPrisonGang
    )
}
