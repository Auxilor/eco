package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.event.WateringCanFillEvent
import net.momirealms.customcrops.api.event.WateringCanWaterPotEvent
import net.momirealms.customcrops.api.event.WateringCanWaterSprinklerEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `watering_can_type`.
 *
 * Matches when the watering can used matches one of the given watering can IDs.
 * Reads the `watering_can_type` filter value.
 */
object FilterWateringCanType : Filter<NoCompileData, Collection<String>>("watering_can_type") {
    override val description = "Matches when the watering can used matches one of the given watering can IDs."
    override val categories = setOf("world")
    override val valueType = ArgType.STRING_LIST

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val wateringCanId = when (val event = data.event) {
            is WateringCanFillEvent -> event.wateringCanConfig().id()
            is WateringCanWaterSprinklerEvent -> event.wateringCanConfig().id()
            is WateringCanWaterPotEvent -> event.wateringCanConfig().id()
            else -> return true
        }

        return value.contains(wateringCanId)
    }
}
