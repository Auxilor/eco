package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops

import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.ConditionIsSeason
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.FilterCustomCropStage
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.FilterCustomCropType
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.FilterFertilizerType
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.FilterWateringCanType
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.TriggerBonemealCrop
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.TriggerHarvestCustomCrop
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.TriggerPlantCustomCrop
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.TriggerUseFertilizer
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl.TriggerUseWateringCan
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the CustomCrops integration's triggers, filters and conditions.
 */
class CustomCropsProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerHarvestCustomCrop,
        TriggerPlantCustomCrop,
        TriggerBonemealCrop,
        TriggerUseFertilizer,
        TriggerUseWateringCan
    )

    override fun getFilters(): List<Filter<*, *>> = listOf(
        FilterCustomCropStage,
        FilterCustomCropType,
        FilterFertilizerType,
        FilterWateringCanType
    )

    override fun getConditions(): List<Condition<*>> = listOf(ConditionIsSeason)
}
