package wiki.ecohub.modules.effectssystem.external.citizens.impl

import net.citizensnpcs.api.event.NPCEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `npc`.
 *
 * Matches when the Citizens NPC involved in the event has one of the given IDs.
 * Reads the `npc` filter value.
 */
object FilterNPC : Filter<NoCompileData, Collection<Int>>("npc") {
    override val description = "Matches when the Citizens NPC involved in the event has one of the given IDs."
    override val categories = setOf("entity")
    override val valueType = ArgType.INT_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a Citizens NPC event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<Int> = config.getInts(key)

    override fun isMet(data: TriggerData, value: Collection<Int>, compileData: NoCompileData): Boolean {
        val event = data.event as? NPCEvent ?: return true

        return value.contains(event.npc.id)
    }
}
