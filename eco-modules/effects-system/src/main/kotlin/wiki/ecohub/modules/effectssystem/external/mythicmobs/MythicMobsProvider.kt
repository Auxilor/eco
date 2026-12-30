package wiki.ecohub.modules.effectssystem.external.mythicmobs

import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.mythicmobs.impl.effect.EffectCastMythicSkill
import wiki.ecohub.modules.effectssystem.external.mythicmobs.impl.listener.MythicMobsTelekinesisListener
import wiki.ecohub.modules.effectssystem.external.mythicmobs.impl.trigger.TriggerTakeMythicDamage
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the MythicMobs integration's listeners, effects and triggers.
 */
class MythicMobsProvider : EffectsSystemProvider {
    override fun getListeners(): Collection<Listener> = listOf(MythicMobsTelekinesisListener)

    override fun getEffects(): List<Effect<*>> = listOf(EffectCastMythicSkill)

    override fun getTriggers(): List<Trigger> = listOf(TriggerTakeMythicDamage)
}
