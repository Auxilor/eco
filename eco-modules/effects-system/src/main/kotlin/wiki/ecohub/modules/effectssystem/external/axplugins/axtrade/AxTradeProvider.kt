package wiki.ecohub.modules.effectssystem.external.axplugins.axtrade

import wiki.ecohub.modules.effectssystem.external.axplugins.axtrade.impl.TriggerPlayerTrade
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the AxTrade integration's triggers.
 */
class AxTradeProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(TriggerPlayerTrade)
}
