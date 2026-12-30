package wiki.ecohub.modules.effectssystem.external.ultimatemobcoins

import nl.chimpgamer.ultimatemobcoins.paper.UltimateMobCoinsPlugin
import org.bukkit.Bukkit
import wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl.EffectGiveMobCoins
import wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl.EffectMobCoinsChanceMultiplier
import wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl.EffectMobCoinsDropMultiplier
import wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl.EffectTakeMobCoins
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the UltimateMobCoins integration's effects.
 */
class UltimateMobCoinsProvider: EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> {
        val base: List<Effect<*>> = listOf(
            EffectMobCoinsDropMultiplier,
            EffectMobCoinsChanceMultiplier
        )

        val plugin = Bukkit.getPluginManager().getPlugin("UltimateMobCoins") as? UltimateMobCoinsPlugin ?: return base

        return base + listOf(
            EffectGiveMobCoins(plugin),
            EffectTakeMobCoins(plugin)
        )
    }
}
