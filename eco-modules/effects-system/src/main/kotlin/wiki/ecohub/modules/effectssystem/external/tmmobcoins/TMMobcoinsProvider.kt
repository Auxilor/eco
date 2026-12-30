package wiki.ecohub.modules.effectssystem.external.tmmobcoins

import wiki.ecohub.modules.effectssystem.external.tmmobcoins.impl.EffectMobCoinsMultiplier
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the TMMobcoins integration's effects.
 */
class TMMobcoinsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(EffectMobCoinsMultiplier)
}
