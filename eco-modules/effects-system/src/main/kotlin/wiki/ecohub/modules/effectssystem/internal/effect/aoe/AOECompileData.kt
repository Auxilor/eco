package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import wiki.ecohub.rules.chain.RichChain

/**
 * Compile data for [EffectAOE].
 *
 * @property shape The compiled shape, or null if the shape is invalid.
 * @property chain The compiled effects to run on each entity, or null if they are invalid.
 */
data class AOECompileData(
    val shape: AOEBlock<*>?,
    val chain: RichChain?
)
