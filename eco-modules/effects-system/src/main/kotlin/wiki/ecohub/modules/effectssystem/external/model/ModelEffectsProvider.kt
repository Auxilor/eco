package wiki.ecohub.modules.effectssystem.external.model

import wiki.ecohub.modules.effectssystem.external.model.impl.EffectPlayAnimation
import wiki.ecohub.modules.effectssystem.external.model.impl.EffectStopAnimation
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the ModelEngine and BetterModel animation effects.
 */
class ModelEffectsProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectPlayAnimation,
        EffectStopAnimation
    )
}
