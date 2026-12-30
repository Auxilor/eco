package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.BoneMealUseEvent
import net.momirealms.customcrops.api.event.CropBreakEvent
import net.momirealms.customcrops.api.event.CropPlantEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `custom_crop_type`.
 *
 * Matches when the crop type ID matches one of the given IDs.
 * Reads the `custom_crop_type` filter value.
 */
object FilterCustomCropType : Filter<NoCompileData, Collection<String>>("custom_crop_type") {
    override val description = "Matches when the crop type ID matches one of the given IDs."
    override val categories = setOf("world")
    override val valueType = ArgType.STRING_LIST

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val cropId = when (val event = data.event) {
            is CropBreakEvent -> event.cropConfig().id()
            is CropPlantEvent -> event.cropConfig().id()
            is BoneMealUseEvent -> event.cropConfig().id()
            else -> return true
        }

        return value.contains(cropId)
    }
}
