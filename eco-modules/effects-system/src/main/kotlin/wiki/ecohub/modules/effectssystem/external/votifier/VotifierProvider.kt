package wiki.ecohub.modules.effectssystem.external.votifier

import wiki.ecohub.modules.effectssystem.external.votifier.impl.FilterVoteService
import wiki.ecohub.modules.effectssystem.external.votifier.impl.TriggerRegisterVote
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the Votifier integration's triggers and filters.
 */
class VotifierProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(TriggerRegisterVote)

    override fun getFilters(): List<Filter<*, *>> = listOf(FilterVoteService)
}
