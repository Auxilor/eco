package wiki.ecohub.modules.effectssystem.external.purpur

import wiki.ecohub.modules.effectssystem.external.purpur.impl.TriggerAnvilModify
import wiki.ecohub.modules.effectssystem.external.purpur.impl.TriggerGrindItem
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the Purpur integration's triggers.
 */
class PurpurProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerGrindItem,
        TriggerAnvilModify
    )

    // I know it's not a plugin but shhhh
}
