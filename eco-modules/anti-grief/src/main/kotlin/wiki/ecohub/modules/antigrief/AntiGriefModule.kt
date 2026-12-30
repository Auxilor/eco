package wiki.ecohub.modules.antigrief

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.antigrief.claim.AntigriefGriefPrevention
import wiki.ecohub.modules.antigrief.claim.AntigriefHuskClaims
import wiki.ecohub.modules.antigrief.claim.AntigriefLands
import wiki.ecohub.modules.antigrief.claim.AntigriefPlotSquared
import wiki.ecohub.modules.antigrief.claim.AntigriefResidence
import wiki.ecohub.modules.antigrief.claim.AntigriefWorldGuard
import wiki.ecohub.modules.antigrief.combat.AntigriefCombatLogX
import wiki.ecohub.modules.antigrief.combat.AntigriefDeluxeCombat
import wiki.ecohub.modules.antigrief.combat.AntigriefPvPManager
import wiki.ecohub.modules.antigrief.entity.AntigriefRPGHorses
import wiki.ecohub.modules.antigrief.faction.AntigriefFactionsUUID
import wiki.ecohub.modules.antigrief.faction.AntigriefHuskTowns
import wiki.ecohub.modules.antigrief.faction.AntigriefKingdoms
import wiki.ecohub.modules.antigrief.faction.AntigriefTowny
import wiki.ecohub.modules.antigrief.skyblock.AntigriefBentoBox
import wiki.ecohub.modules.antigrief.skyblock.AntigriefFabledSkyBlock
import wiki.ecohub.modules.antigrief.skyblock.AntigriefIridiumSkyblock
import wiki.ecohub.modules.antigrief.skyblock.AntigriefSuperiorSkyblock2
import wiki.ecohub.provider.ExternalProviderLoader

/**
 * Antigrief integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class AntiGriefModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("IridiumSkyblock") { AntigriefIridiumSkyblock() },
        ExternalProviderLoader("DeluxeCombat") { AntigriefDeluxeCombat() },
        ExternalProviderLoader("SuperiorSkyblock2") { AntigriefSuperiorSkyblock2() },
        ExternalProviderLoader("BentoBox") { AntigriefBentoBox() },
        ExternalProviderLoader("WorldGuard") { AntigriefWorldGuard() },
        ExternalProviderLoader("GriefPrevention") { AntigriefGriefPrevention() },
        ExternalProviderLoader("FactionsUUID") { AntigriefFactionsUUID() },
        ExternalProviderLoader("Towny") { AntigriefTowny() },
        ExternalProviderLoader("Lands") { AntigriefLands(it) },
        ExternalProviderLoader("Kingdoms") { AntigriefKingdoms() },
        ExternalProviderLoader("RPGHorses") { AntigriefRPGHorses() },
        ExternalProviderLoader("Residence") { AntigriefResidence() },
        ExternalProviderLoader("HuskTowns") { AntigriefHuskTowns() },
        ExternalProviderLoader("HuskClaims") { AntigriefHuskClaims() },
        ExternalProviderLoader("CombatLogX") { AntigriefCombatLogX() },
        ExternalProviderLoader("PvPManager") { AntigriefPvPManager() },
        ExternalProviderLoader("FabledSkyblock") { AntigriefFabledSkyBlock() },
        ExternalProviderLoader("PlotSquared") { AntigriefPlotSquared() }
    )
}
