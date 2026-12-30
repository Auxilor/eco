package wiki.ecohub.modules.effectssystem.external.worldedit

import wiki.ecohub.modules.effectssystem.external.worldedit.impl.EffectPasteSchematic
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the WorldEdit integration's effects. Loaded for WorldEdit or FastAsyncWorldEdit, which
 * cannot run together.
 *
 * @param pluginName The name of the WorldEdit plugin installed.
 */
class WorldEditProvider(
    private val pluginName: String
) : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(EffectPasteSchematic(pluginName))
}
