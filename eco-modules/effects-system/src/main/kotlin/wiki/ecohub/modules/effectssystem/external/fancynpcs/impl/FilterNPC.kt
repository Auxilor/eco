package wiki.ecohub.modules.effectssystem.external.fancynpcs.impl

import de.oliver.fancynpcs.api.events.NpcInteractEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `npc`.
 *
 * Matches when the FancyNPCs NPC involved in the event has one of the given IDs.
 * Reads the `npc` filter value.
 */
object FilterNPC : Filter<NoCompileData, Collection<String>>("npc") {
    override val description = "Matches when the FancyNPCs NPC involved in the event has one of the given IDs."
    override val categories = setOf("entity")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a FancyNPCs interact event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? NpcInteractEvent ?: return true

        return value.contains(event.npc.data.id)
    }
}
