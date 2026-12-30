package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import net.luckperms.api.event.node.NodeMutateEvent
import net.luckperms.api.model.data.DataType
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the LuckPerms data that changed is of one of the given types.
 *
 * Registered as the `lp_data_type` filter. Reads the `lp_data_type` key as the filter value.
 */
object FilterLpDataType : Filter<NoCompileData, Collection<String>>("lp_data_type") {
    override val description = "Matches when the LuckPerms data that changed is of one of the given types."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val valueEnumClass = DataType::class
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "NORMAL is persistent data, TRANSIENT is data that is lost on server restart.",
        "Fails when the trigger did not change any LuckPerms data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val dataType = dataTypeName(event) ?: return false

        return value.containsIgnoreCase(dataType)
    }

    private fun dataTypeName(event: LuckPermsEvent): String? = (event as? NodeMutateEvent)?.run { dataType.name }
}
