package wiki.ecohub.modules.effectssystem.external.flaremobcoins

import wiki.ecohub.modules.effectssystem.external.flaremobcoins.impl.EffectMobCoinsMultiplier
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the FlareMobcoins integration's effects.
 */
class FlareMobcoinsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(EffectMobCoinsMultiplier)
}
