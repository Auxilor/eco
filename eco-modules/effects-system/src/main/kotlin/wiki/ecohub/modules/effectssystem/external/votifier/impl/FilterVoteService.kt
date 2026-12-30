package wiki.ecohub.modules.effectssystem.external.votifier.impl

import com.vexsoftware.votifier.model.VotifierEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `vote_service`.
 *
 * Matches when the vote service name matches one of the given service names.
 * Reads the `vote_service` filter value.
 */
object FilterVoteService : Filter<NoCompileData, Collection<String>>("vote_service") {
    override val description = "Matches when the vote service name matches one of the given service names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a Votifier event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? VotifierEvent ?: return true
        val service = event.vote.serviceName ?: return true

        return value.contains(service)
    }
}
