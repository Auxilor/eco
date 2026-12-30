package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.CropBreakEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `custom_crop_stage`.
 *
 * Matches when the broken crop's stage item ID matches one of the given IDs.
 * Reads the `custom_crop_stage` filter value.
 */
object FilterCustomCropStage : Filter<NoCompileData, Collection<String>>("custom_crop_stage") {
    override val description = "Matches when the broken crop's stage item ID matches one of the given IDs."
    override val categories = setOf("world")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a CustomCrops crop break event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? CropBreakEvent ?: return true

        return value.contains(event.cropStageItemID())
    }
}
