package wiki.ecohub.modules.effectssystem.external.phoenixnpcs.impl

import com.phoenixplugins.phoenixnpcs.api.events.NpcEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `phoenix_npc`.
 *
 * Matches when the PhoenixNPCs NPC involved in the event has one of the given IDs.
 * Reads the `phoenix_npc` filter value.
 */
object FilterPhoenixNPC : Filter<NoCompileData, Collection<String>>("phoenix_npc") {
    override val description = "Matches when the PhoenixNPCs NPC involved in the event has one of the given IDs."
    override val categories = setOf("entity")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a PhoenixNPCs NPC event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? NpcEvent ?: return true

        return value.contains(event.npc.identifier)
    }
}
