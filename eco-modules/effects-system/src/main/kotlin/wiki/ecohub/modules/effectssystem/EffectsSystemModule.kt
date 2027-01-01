package wiki.ecohub.modules.effectssystem

import org.bukkit.event.Listener
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.core.time.DateClock
import wiki.ecohub.core.time.dispatchForOnlinePlayers
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.stdlib.ClassUtils
import wiki.ecohub.modules.effectssystem.external.auraskills.AuraSkillsProvider
import wiki.ecohub.modules.effectssystem.external.axplugins.axenvoy.AxEnvoyProvider
import wiki.ecohub.modules.effectssystem.external.axplugins.axtrade.AxTradeProvider
import wiki.ecohub.modules.effectssystem.external.citizens.CitizensProvider
import wiki.ecohub.modules.effectssystem.external.cmi.CMIProvider
import wiki.ecohub.modules.effectssystem.external.customblocks.craftengine.CraftEngineProvider
import wiki.ecohub.modules.effectssystem.external.customblocks.itemsadder.ItemsAdderProvider
import wiki.ecohub.modules.effectssystem.external.customblocks.nexo.NexoProvider
import wiki.ecohub.modules.effectssystem.external.customblocks.oraxen.OraxenProvider
import wiki.ecohub.modules.effectssystem.external.ecobits.EcoBitsProvider
import wiki.ecohub.modules.effectssystem.external.edprisoncore.EdPrisonCoreProvider
import wiki.ecohub.modules.effectssystem.external.fancynpcs.FancyNPCsProvider
import wiki.ecohub.modules.effectssystem.external.flaremobcoins.FlareMobcoinsProvider
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.HuskClaimsProvider
import wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.HuskTownsProvider
import wiki.ecohub.modules.effectssystem.external.jobs.JobsProvider
import wiki.ecohub.modules.effectssystem.external.lands.LandsProvider
import wiki.ecohub.modules.effectssystem.external.levelledmobs.LevelledMobsProvider
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsProvider
import wiki.ecohub.modules.effectssystem.external.mcmmo.McmmoEffectsProvider
import wiki.ecohub.modules.effectssystem.external.model.ModelEffectsProvider
import wiki.ecohub.modules.effectssystem.external.multiverseinventories.MultiverseInventoriesProvider
import wiki.ecohub.modules.effectssystem.external.mythicmobs.MythicMobsProvider
import wiki.ecohub.modules.effectssystem.external.notbounties.NotBountiesProvider
import wiki.ecohub.modules.effectssystem.external.paper.PaperProvider
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.PhantomDungeonsProvider
import wiki.ecohub.modules.effectssystem.external.phoenixnpcs.PhoenixNPCsProvider
import wiki.ecohub.modules.effectssystem.external.plotsquared.PlotSquaredProvider
import wiki.ecohub.modules.effectssystem.external.purpur.PurpurProvider
import wiki.ecohub.modules.effectssystem.external.pyrofishingpro.PyroFishingProProvider
import wiki.ecohub.modules.effectssystem.external.rosestacker.RoseStackerProvider
import wiki.ecohub.modules.effectssystem.external.shopkeepers.ShopkeepersProvider
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.SkinsRestorerProvider
import wiki.ecohub.modules.effectssystem.external.smartpets.SmartPetsProvider
import wiki.ecohub.modules.effectssystem.external.spigot.SpigotProvider
import wiki.ecohub.modules.effectssystem.external.tab.TabProvider
import wiki.ecohub.modules.effectssystem.external.tmmobcoins.TMMobcoinsProvider
import wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.UltimateMobCoinsProvider
import wiki.ecohub.modules.effectssystem.external.vault.VaultProvider
import wiki.ecohub.modules.effectssystem.external.votifier.VotifierProvider
import wiki.ecohub.modules.effectssystem.external.worldedit.WorldEditProvider
import wiki.ecohub.modules.effectssystem.external.worldguard.WorldGuardProvider
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.CustomCropsProvider
import wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing.CustomFishingProvider
import wiki.ecohub.modules.effectssystem.internal.effect.bossbar.BossBarProgressPlaceholder
import wiki.ecohub.modules.effectssystem.internal.effect.drop.EffectTelekinesis
import wiki.ecohub.modules.effectssystem.internal.effect.drop.TelekinesisChainDrops
import wiki.ecohub.modules.effectssystem.internal.effect.drop.TelekinesisLeafDecay
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerMeleeAttack
import wiki.ecohub.modules.effectssystem.internal.trigger.movement.TriggerMove
import wiki.ecohub.modules.effectssystem.internal.trigger.player.HotkeyListener
import wiki.ecohub.modules.effectssystem.internal.trigger.player.TriggerHotkey
import wiki.ecohub.modules.effectssystem.internal.trigger.time.TriggerDateBoundary
import wiki.ecohub.modules.effectssystem.internal.trigger.workstation.WorkstationUsers
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.rules.argument.EffectArgument
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerGroup
import wiki.ecohub.rules.trigger.Triggers
import wiki.ecohub.rules.trigger.placeholder.TriggerPlaceholder
import java.io.File
import java.lang.reflect.Modifier
import java.util.jar.JarFile

/**
 * The effects system, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class EffectsSystemModule(context: ExtensionContext) : Extension(context), EffectsSystemProvider {
    /**
     * Every component object in [INTERNAL_PACKAGE], found by scanning this module's classes.
     *
     * A component marked with [RequiresModule] that cannot even be created without its module is
     * left out here; the rest are filtered when registered.
     *
     * Every class is scanned rather than subtypes of each component type, as components can
     * extend kernel classes (such as `MineBlockEffect`) that are outside the scanned package.
     */
    private val components: List<Any> by lazy {
        val classLoader = javaClass.classLoader
        val internalPath = INTERNAL_PACKAGE.replace(oldChar = '.', newChar = '/') + "/"

        JarFile(File(javaClass.protectionDomain.codeSource.location.toURI())).use { jar ->
            jar.entries().asSequence()
                .map { it.name }
                .filter { it.startsWith(internalPath) && it.endsWith(".class") }
                .map { it.removeSuffix(".class").replace(oldChar = '/', newChar = '.') }
                .toList()
        }
            .asSequence()
            .mapNotNull { name -> runCatching { Class.forName(name, false, classLoader) }.getOrNull() }
            .filter { clazz -> COMPONENT_TYPES.any { it.isAssignableFrom(clazz) } }
            .mapNotNull { clazz ->
                runCatching {
                    clazz.fields
                        .firstOrNull { it.name == "INSTANCE" && Modifier.isStatic(it.modifiers) && it.type == clazz }
                        ?.get(null)
                }.getOrElse { exception ->
                    val module = clazz.getAnnotation(RequiresModule::class.java)?.id
                    if (module == null || Eco.get().getEcoPlugin().modules[module] != null) {
                        throw exception
                    }
                    plugin.logger.warning("Disabled ${clazz.simpleName}: module $module did not load")
                    null
                }
            }
            .toList()
    }

    /**
     * Implementation notes:
     * - The module loads itself as a provider, so [EffectsSystemProvider.onLoad] registers the
     *   components found in [INTERNAL_PACKAGE].
     */
    override fun handleEnable() {
        for (trigger in TriggerDateBoundary.values) {
            DateClock.onEdge(trigger.period, trigger.edge) { trigger.dispatchForOnlinePlayers() }
        }

        BossBarProgressPlaceholder(plugin).register()

        components.filterIsInstance<TriggerGroup>().forEach(Triggers::register)
        plugin.externalProviderManager.load(this)

        if (Platform.current.isPaper) {
            plugin.externalProviderManager.load(PaperProvider())
        } else {
            plugin.externalProviderManager.load(SpigotProvider())
        }

        if (ClassUtils.exists("org.purpurmc.purpur.event.inventory.AnvilTakeResultEvent")) {
            plugin.externalProviderManager.load(PurpurProvider())
        }

        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    override fun getEffects(): List<Effect<*>> = components.filterIsInstance<Effect<*>>()

    override fun getEffectArguments(): List<EffectArgument<*>> = components.filterIsInstance<EffectArgument<*>>()

    @Suppress("DEPRECATION")
    override fun getTriggers(): List<Trigger> =
        components.filterIsInstance<Trigger>() + TriggerDateBoundary.values + TriggerHotkey.values

    override fun getFilters(): List<Filter<*, *>> = components.filterIsInstance<Filter<*, *>>()

    override fun getConditions(): List<Condition<*>> = components.filterIsInstance<Condition<*>>()

    override fun getMutators(): List<Mutator<*>> = components.filterIsInstance<Mutator<*>>()

    override fun getTriggerPlaceholders(): List<TriggerPlaceholder> = components.filterIsInstance<TriggerPlaceholder>()

    override fun getListeners(): Collection<Listener> = buildList {
        add(HotkeyListener)
        add(TelekinesisChainDrops)
        add(TelekinesisLeafDecay)
        add(WorkstationUsers)

        if (Platform.current.isPaper) {
            add(TriggerMove.PaperExclusiveListeners)
            add(EffectTelekinesis.PaperExclusiveListeners)

            if (Prerequisite.hasVersion(major = 26, minor = 1, patch = 0).isMet) {
                add(TriggerMeleeAttack.PaperExclusiveListeners())
            }
        }
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        @IntegrationInfo(description = "Armor effects update correctly when switching worlds")
        ExternalProviderLoader("Multiverse-Inventories") { MultiverseInventoriesProvider(plugin) },

        @IntegrationInfo(category = "skills")
        ExternalProviderLoader("AuraSkills") { AuraSkillsProvider() },
        @IntegrationInfo(name = "Jobs Reborn", category = "skills")
        ExternalProviderLoader("Jobs") { JobsProvider() },
        ExternalProviderLoader("CMI") { CMIProvider() },
        @IntegrationInfo(description = "Mob level placeholders", category = "models")
        ExternalProviderLoader("LevelledMobs") { LevelledMobsProvider() },
        @IntegrationInfo(description = "Stacked mobs correctly fire breed, death, and kill triggers; placeholders")
        ExternalProviderLoader("RoseStacker") { RoseStackerProvider() },
        @IntegrationInfo(category = "skills")
        ExternalProviderLoader("mcMMO") { McmmoEffectsProvider() },
        @IntegrationInfo(category = "npcs")
        ExternalProviderLoader("Citizens") { CitizensProvider() },
        @IntegrationInfo(category = "npcs")
        ExternalProviderLoader("Shopkeepers") { ShopkeepersProvider() },
        ExternalProviderLoader("TMMobcoins") { TMMobcoinsProvider() },
        ExternalProviderLoader("FlareMobcoins") { FlareMobcoinsProvider() },
        ExternalProviderLoader("Vault") { VaultProvider() },
        ExternalProviderLoader("WorldGuard") { WorldGuardProvider() },
        ExternalProviderLoader("WorldEdit") { WorldEditProvider("WorldEdit") },
        ExternalProviderLoader("FastAsyncWorldEdit") { WorldEditProvider("FastAsyncWorldEdit") },
        ExternalProviderLoader("TAB") { TabProvider() },
        ExternalProviderLoader("AxEnvoy") { AxEnvoyProvider() },
        ExternalProviderLoader("AxTrade") { AxTradeProvider() },
        @IntegrationInfo(name = "NuVotifier")
        ExternalProviderLoader("Votifier") { VotifierProvider() },
        ExternalProviderLoader("ModelEngine") { ModelEffectsProvider() },
        ExternalProviderLoader("BetterModel") { ModelEffectsProvider() },
        @IntegrationInfo(category = "npcs")
        ExternalProviderLoader("FancyNpcs") { FancyNPCsProvider() },
        @IntegrationInfo(category = "npcs")
        ExternalProviderLoader("PhoenixNPCs") { PhoenixNPCsProvider() },
        ExternalProviderLoader("UltimateMobCoins") { UltimateMobCoinsProvider() },
        ExternalProviderLoader("HuskTowns") { HuskTownsProvider() },
        ExternalProviderLoader("HuskClaims") { HuskClaimsProvider() },
        ExternalProviderLoader("CustomCrops") { CustomCropsProvider() },
        ExternalProviderLoader("CustomFishing") { CustomFishingProvider() },
        ExternalProviderLoader("PyroFishingPro") { PyroFishingProProvider() },
        ExternalProviderLoader("Lands") { LandsProvider() },
        ExternalProviderLoader("PlotSquared") { PlotSquaredProvider() },
        ExternalProviderLoader("NotBounties") { NotBountiesProvider() },
        ExternalProviderLoader("LuckPerms") { LuckPermsProvider() },
        @IntegrationInfo(description = "Currency gains fire the `gain_currency` trigger")
        ExternalProviderLoader("EcoBits") { EcoBitsProvider() },
        ExternalProviderLoader("MythicMobs") { MythicMobsProvider() },
        @IntegrationInfo(category = "blocks")
        ExternalProviderLoader("Nexo") { NexoProvider() },
        @IntegrationInfo(category = "blocks")
        ExternalProviderLoader("Oraxen") { OraxenProvider() },
        @IntegrationInfo(category = "blocks")
        ExternalProviderLoader("ItemsAdder") { ItemsAdderProvider() },
        @IntegrationInfo(category = "blocks")
        ExternalProviderLoader("CraftEngine") { CraftEngineProvider() },
        ExternalProviderLoader("SkinsRestorer") { SkinsRestorerProvider() },
        ExternalProviderLoader("SmartPets") { SmartPetsProvider() }
    ) + getPrisonLoaders()

    private fun getPrisonLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("EdPrison") { EdPrisonCoreProvider() },
        ExternalProviderLoader("PhantomDungeons") { PhantomDungeonsProvider() }
    )

    private companion object {
        const val INTERNAL_PACKAGE = "wiki.ecohub.modules.effectssystem.internal"

        val COMPONENT_TYPES = listOf(
            Effect::class.java,
            EffectArgument::class.java,
            Trigger::class.java,
            TriggerGroup::class.java,
            Filter::class.java,
            Condition::class.java,
            Mutator::class.java,
            TriggerPlaceholder::class.java
        )
    }
}
