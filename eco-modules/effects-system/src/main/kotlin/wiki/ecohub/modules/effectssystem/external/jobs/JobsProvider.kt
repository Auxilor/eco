package wiki.ecohub.modules.effectssystem.external.jobs

import wiki.ecohub.modules.effectssystem.external.jobs.impl.EffectJobsMoneyMultiplier
import wiki.ecohub.modules.effectssystem.external.jobs.impl.EffectJobsXpMultiplier
import wiki.ecohub.modules.effectssystem.external.jobs.impl.TriggerJobsLevelUp
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the Jobs integration's effects and triggers.
 */
class JobsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectJobsXpMultiplier,
        EffectJobsMoneyMultiplier
    )

    override fun getTriggers(): List<Trigger> = listOf(TriggerJobsLevelUp)
}
