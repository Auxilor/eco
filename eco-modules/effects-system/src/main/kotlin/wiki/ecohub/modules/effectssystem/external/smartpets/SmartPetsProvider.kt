package wiki.ecohub.modules.effectssystem.external.smartpets

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpActivePetType
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpEvolutionStageAbove
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpHasActivePet
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpHasSkill
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpPetBehavior
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpPetLevelAbove
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpPetLevelBelow
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpStatAbove
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.ConditionSpStatBelow
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.EffectSpEvolvePet
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.EffectSpGiveStat
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.EffectSpGiveXp
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.EffectSpUnlockSkill
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.EffectSpXpMultiplier
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpCause
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpInteraction
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpInteractionPositive
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpInteractionResult
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpPetId
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpPetType
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpSkill
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpStat
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.FilterSpXpSource
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpAdoptPet
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpEvolve
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpGainStat
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpGainXp
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpInteract
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpLevelUp
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpLoseStat
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpRemovePet
import wiki.ecohub.modules.effectssystem.external.smartpets.impl.TriggerSpUnlockSkill
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the SmartPets effects, triggers, filters and conditions.
 *
 * Also registers [SmartPetsRefreshListener] so pet changes refresh player effects.
 */
class SmartPetsProvider : EffectsSystemProvider {
    override fun getListeners(): Collection<Listener> = listOf(SmartPetsRefreshListener)

    override fun getEffects(): List<Effect<*>> = listOf(
        EffectSpEvolvePet,
        EffectSpGiveStat,
        EffectSpGiveXp,
        EffectSpUnlockSkill,
        EffectSpXpMultiplier
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerSpAdoptPet,
        TriggerSpEvolve,
        TriggerSpGainStat,
        TriggerSpGainXp,
        TriggerSpInteract,
        TriggerSpLevelUp,
        TriggerSpLoseStat,
        TriggerSpRemovePet,
        TriggerSpUnlockSkill
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterSpCause,
        FilterSpInteraction,
        FilterSpInteractionPositive,
        FilterSpInteractionResult,
        FilterSpPetId,
        FilterSpPetType,
        FilterSpSkill,
        FilterSpStat,
        FilterSpXpSource
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionSpActivePetType,
        ConditionSpEvolutionStageAbove,
        ConditionSpHasActivePet,
        ConditionSpHasSkill,
        ConditionSpPetBehavior,
        ConditionSpPetLevelAbove,
        ConditionSpPetLevelBelow,
        ConditionSpStatAbove,
        ConditionSpStatBelow
    )
}
