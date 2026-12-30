package wiki.ecohub.modules.effectssystem.external.mcmmo

import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.ConditionHasMcMMOLevel
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.ConditionMcMMOAbilityOnCooldown
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.EffectGiveMcMMOXp
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.EffectMcMMOXpMultiplier
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.FilterMcMMOAbility
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.FilterMcMMOSkill
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.TriggerGainMcMMOXp
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.TriggerLevelDownMcMMO
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.TriggerLevelUpMcMMO
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.TriggerMcMMOAbilityActivate
import wiki.ecohub.modules.effectssystem.external.mcmmo.impl.TriggerMcMMOAbilityDeactivate
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the McMMO integration's effects, triggers, filters and conditions.
 */
class McmmoEffectsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectMcMMOXpMultiplier,
        EffectGiveMcMMOXp
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerGainMcMMOXp,
        TriggerLevelUpMcMMO,
        TriggerLevelDownMcMMO,
        TriggerMcMMOAbilityActivate,
        TriggerMcMMOAbilityDeactivate
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterMcMMOSkill,
        FilterMcMMOAbility
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionHasMcMMOLevel,
        ConditionMcMMOAbilityOnCooldown
    )
}
