package wiki.ecohub.modules.effectssystem.external.spigot

import wiki.ecohub.modules.effectssystem.external.spigot.impl.EffectElytraBoostSaveChanceSpigot
import wiki.ecohub.modules.effectssystem.external.spigot.impl.TriggerVillagerTradeSpigot
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.Trigger

/**
 * Spigot versions of components that Paper builds from its own events, loaded only off Paper.
 */
class SpigotProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectElytraBoostSaveChanceSpigot
    )

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerVillagerTradeSpigot
    )

    override fun getConditions(): List<Condition<*>> = emptyList()
}
