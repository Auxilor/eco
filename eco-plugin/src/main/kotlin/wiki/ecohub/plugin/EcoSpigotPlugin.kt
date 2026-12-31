package wiki.ecohub.plugin

import net.kyori.adventure.platform.bukkit.BukkitAudiences
import net.kyori.adventure.text.Component
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import wiki.ecohub.commands.ecoCommand
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.config.file.EcoLoadableConfig
import wiki.ecohub.config.file.EcoUpdatableConfig
import wiki.ecohub.config.file.LoadableConfig
import wiki.ecohub.config.file.SimpleConfigHandler
import wiki.ecohub.config.lang.JarLangSource
import wiki.ecohub.config.lang.LangFiles
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.config.toMap
import wiki.ecohub.core.Eco
import wiki.ecohub.core.EcoEnchantmentApi
import wiki.ecohub.core.EcoEntityApi
import wiki.ecohub.core.EcoItemApi
import wiki.ecohub.core.EcoServerApi
import wiki.ecohub.core.Version
import wiki.ecohub.core.command.CommandsYml
import wiki.ecohub.core.command.CustomCommands
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.dispatchedTriggerFactory
import wiki.ecohub.core.event.EcoEventManager
import wiki.ecohub.core.event.EntityDeathByEntityListeners
import wiki.ecohub.core.event.NaturalExpGainListenersPaper
import wiki.ecohub.core.event.NaturalExpGainListenersSpigot
import wiki.ecohub.core.event.PlayerJumpListenersPaper
import wiki.ecohub.core.event.PlayerJumpListenersSpigot
import wiki.ecohub.core.event.armor.ArmorChangeEventListeners
import wiki.ecohub.core.event.armor.ArmorListener
import wiki.ecohub.core.event.armor.ArmorListenerPaper
import wiki.ecohub.core.event.patch.PlayerHealthPatch
import wiki.ecohub.core.event.patch.UnconsumablePatch
import wiki.ecohub.core.event.patch.UnenchantablePatch
import wiki.ecohub.core.event.patch.UngrindablePatch
import wiki.ecohub.core.experienceBars
import wiki.ecohub.core.hasLoaded
import wiki.ecohub.core.nms.EcoProxyFactory
import wiki.ecohub.core.nms.entity.ThrownTridentProxy
import wiki.ecohub.core.nms.entity.WaypointHandlerProxy
import wiki.ecohub.core.nms.item.DisplayNameProxy
import wiki.ecohub.core.nms.item.FastItemStackFactoryProxy
import wiki.ecohub.core.nms.item.SkullProxy
import wiki.ecohub.core.nms.item.SkullTextures
import wiki.ecohub.core.nms.packet.PacketHandlerProxy
import wiki.ecohub.core.nms.packet.PacketListener
import wiki.ecohub.core.nms.server.CommonsInitializerProxy
import wiki.ecohub.core.nms.server.DisplayRecordsProxy
import wiki.ecohub.core.nms.server.MiniMessageTranslatorProxy
import wiki.ecohub.core.persistentActionBars
import wiki.ecohub.core.platform.EcoMetadataValueFactory
import wiki.ecohub.core.platform.EcoNamespacedKeyFactory
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.EcoLogger
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.EcoPropsParser
import wiki.ecohub.core.plugin.LibreforgeDeprecations
import wiki.ecohub.core.plugin.NOOPLogger
import wiki.ecohub.core.plugin.PluginLike
import wiki.ecohub.core.plugin.PluginProps
import wiki.ecohub.core.plugin.Plugins
import wiki.ecohub.core.plugin.startup.ConflictFinder
import wiki.ecohub.core.plugin.startup.OutdatedPlugins
import wiki.ecohub.core.plugin.startup.ServerLocking
import wiki.ecohub.core.price.Prices
import wiki.ecohub.core.price.factory.PriceFactoryEconomy
import wiki.ecohub.core.price.factory.PriceFactoryXP
import wiki.ecohub.core.price.factory.PriceFactoryXPLevels
import wiki.ecohub.core.price.globalPointsPlaceholder
import wiki.ecohub.core.price.pointsPlaceholder
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.core.scheduler.bukkit.EcoSchedulerBukkit
import wiki.ecohub.core.scheduler.folia.EcoSchedulerFolia
import wiki.ecohub.core.stdlib.ClassUtils
import wiki.ecohub.core.time.DateClock
import wiki.ecohub.core.time.DateEdge
import wiki.ecohub.core.time.DatePeriod
import wiki.ecohub.core.time.holiday.Holidays
import wiki.ecohub.core.time.holiday.HolidaysYml
import wiki.ecohub.core.time.season.Seasons
import wiki.ecohub.core.time.season.SeasonsYml
import wiki.ecohub.data.ExternalDataStore
import wiki.ecohub.data.KeyRegistry
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.PlayerProfileResolver
import wiki.ecohub.data.profile.ProfileHandler
import wiki.ecohub.data.profile.ProfileLoadListener
import wiki.ecohub.data.profile.isSavedLocally
import wiki.ecohub.data.profile.migration.DataYml
import wiki.ecohub.data.profile.migration.MavenVersionToStringAdapter
import wiki.ecohub.data.profile.migration.VersionToStringAdapter
import wiki.ecohub.data.profile.serverProfileUUID
import wiki.ecohub.external.PAPIExpansion
import wiki.ecohub.external.bstats.MetricHandler
import wiki.ecohub.external.hologram.HologramTracker
import wiki.ecohub.external.placeholder.PlaceholderProviderPAPI
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.BonemealedBlocks
import wiki.ecohub.game.block.lookup.BlockArgParsers
import wiki.ecohub.game.block.placed.BlockDestroyListener
import wiki.ecohub.game.block.placed.PlayerBlockListener
import wiki.ecohub.game.block.placed.PlayerPlacedMarkers
import wiki.ecohub.game.drop.CollatedRunnable
import wiki.ecohub.game.entity.ArrowDataListener
import wiki.ecohub.game.entity.DamageTypes
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.SpawnerMobListener
import wiki.ecohub.game.entity.SpiderClimbing
import wiki.ecohub.game.entity.lookup.EntityArgParsers
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.ThrownTridents
import wiki.ecohub.game.item.lookup.ItemArgParsers
import wiki.ecohub.game.lookup.CustomBlockTag
import wiki.ecohub.game.lookup.CustomEntityTag
import wiki.ecohub.game.lookup.CustomTag
import wiki.ecohub.game.lookup.SegmentParserGroup
import wiki.ecohub.game.lookup.SegmentParserUseIfPresent
import wiki.ecohub.game.lookup.TagsYml
import wiki.ecohub.game.particle.ParticleFactoryDustTransition
import wiki.ecohub.game.particle.ParticleFactoryEntityEffect
import wiki.ecohub.game.particle.ParticleFactoryRGB
import wiki.ecohub.game.particle.Particles
import wiki.ecohub.math.expression.EcoExpressionEnvironmentBuilder
import wiki.ecohub.math.expression.ExpressionEvaluator
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo
import wiki.ecohub.provider.content.CustomItemsProvider
import wiki.ecohub.provider.content.ExternalCustomBlocksService
import wiki.ecohub.provider.content.ExternalCustomEntitiesService
import wiki.ecohub.provider.content.ExternalCustomItemsService
import wiki.ecohub.provider.economy.ExternalShopService
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.provider.protection.AnticheatProvider
import wiki.ecohub.provider.protection.AntigriefProvider
import wiki.ecohub.rules.argument.CustomEffectArguments
import wiki.ecohub.rules.chain.ChainsYml
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.EffectDataFixer
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.holder.HolderLifecycle
import wiki.ecohub.rules.holder.HolderStates
import wiki.ecohub.rules.holder.ItemRefreshListener
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.TriggerOptions
import wiki.ecohub.rules.trigger.Triggers
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayRecorder
import wiki.ecohub.ui.display.DisplayRefresher
import wiki.ecohub.ui.display.ItemFlagDisplay
import wiki.ecohub.ui.display.actionbar.ActionBarProvider
import wiki.ecohub.ui.display.actionbar.PersistentActionBar
import wiki.ecohub.ui.display.actionbar.PersistentActionBarTicker
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.display.experiencebar.ExperienceBar
import wiki.ecohub.ui.display.experiencebar.ExperienceBarProvider
import wiki.ecohub.ui.display.experiencebar.ExperienceBarTicker
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderParser
import wiki.ecohub.ui.placeholder.PlaceholdersYml
import wiki.ecohub.ui.placeholder.custom.CustomPlaceholders
import java.net.URLClassLoader
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

private val loadedEcoPlugins = ConcurrentHashMap<String, EcoPlugin>()
private val DEFAULT_PROFILE_RESOLVER = PlayerProfileResolver { it.uniqueId }

private const val BOSS_BAR_EXPIRY_TICKS = 5L

/**
 * The eco plugin itself, and the implementation of [Eco].
 */
class EcoSpigotPlugin :
    EcoPlugin(),
    Eco,
    EcoItemApi by SpigotItems,
    EcoEnchantmentApi by SpigotEnchantments,
    EcoEntityApi by SpigotEntities,
    EcoServerApi by SpigotServer {
    init {
        plugin = this
    }

    /**
     * eco's chains.yml.
     */
    val chainsYml = ChainsYml(this)
    /**
     * eco's tags.yml.
     */
    val tagsYml = TagsYml(this)
    /**
     * eco's holidays.yml.
     */
    val holidaysYml = HolidaysYml(this)
    /**
     * eco's seasons.yml.
     */
    val seasonsYml = SeasonsYml(this)
    /**
     * eco's placeholders.yml.
     */
    val placeholdersYml = PlaceholdersYml(this)
    /**
     * eco's commands.yml.
     */
    val commandsYml = CommandsYml(this)


    private val configCategories = listOf(
        CustomEffectArguments
    )

    private val itemFlagDisplay = ItemFlagDisplay(this)

    /**
     * The adventure audience provider, only present on servers without native adventure support.
     */
    private var bukkitAudiences: BukkitAudiences? = null

    /**
     * Sends displayed items to players again after reloads.
     */
    val displayRefresher = DisplayRefresher(this) { getProxy(PacketHandlerProxy::class.java).clearDisplayFrame(it) }

    /**
     * Picks and sends every player's persistent action bar.
     */
    private val persistentActionBarTicker = PersistentActionBarTicker(this, persistentActionBars)

    private val experienceBarTicker = ExperienceBarTicker(this, experienceBars)

    /**
     * Implementation notes:
     * - `val className = listOf`: Handle with shadow.
     */
    init {
        ItemArgParsers.all.forEach(Items::registerArgParser)

        BlockArgParsers.all.forEach(Blocks::registerArgParser)

        EntityArgParsers.all.forEach(Entities::registerArgParser)

        Prices.registerDefaultPriceFactory(PriceFactoryEconomy)
        Prices.registerDefaultPriceFactory(PriceFactoryXPLevels)
        Prices.registerDefaultPriceFactory(PriceFactoryXP)

        Particles.registerParticleFactory(ParticleFactoryRGB)
        Particles.registerParticleFactory(ParticleFactoryDustTransition)
        Particles.registerParticleFactory(ParticleFactoryEntityEffect)

        SegmentParserGroup.register()
        SegmentParserUseIfPresent.register()

        ExternalCustomItemsService.registerProviders()
        ExternalCustomBlocksService.registerProviders()

        ExternalDataStore.registerAdapter(VersionToStringAdapter)
        val className = listOf(
            "org",
            "apache",
            "maven",
            "artifact",
            "versioning",
            "DefaultArtifactVersion"
        ).joinToString(".")
        if (ClassUtils.exists(className)) {
            ExternalDataStore.registerAdapter(MavenVersionToStringAdapter(className))
        }
    }

    /**
     * data.yml, where eco stores its internal data.
     *
     * Lazy, because constructing the config recreates data.yml from the jar. A server that has
     * finished migrating never touches it, and so never grows the file back.
     */
    private val lazyDataYml = lazy { DataYml(this) }
    /**
     * eco's data.yml, created on first access.
     */
    val dataYml: DataYml by lazyDataYml

    /**
     * The handler responsible for loading and saving player profiles.
     */
    val profileHandler = ProfileHandler(this, lazyDataYml)

    /**
     * Tracks which players can see which holograms, created on first access.
     */
    val hologramTracker: HologramTracker by lazy { HologramTracker(this) }

    private val profileWriteListeners = CopyOnWriteArrayList<(UUID, PersistentDataKey<*>, Any) -> Unit>()

    private val profileMigrationListeners = CopyOnWriteArrayList<() -> Unit>()

    init {
        getProxy(CommonsInitializerProxy::class.java).init(this)
        SkullTextures.proxy = getProxy(SkullProxy::class.java)
    }

    private val placeholderParser = PlaceholderParser(
        progressBarCharacter = this.configYml.getString("progress-bar.character").firstOrNull() ?: '|',
        progressBarBars = this.configYml.getInt("progress-bar.bars"),
        progressBarCompleteFormat = this.configYml.getString("progress-bar.complete-format"),
        progressBarInProgressFormat = this.configYml.getString("progress-bar.in-progress-format"),
        progressBarIncompleteFormat = this.configYml.getString("progress-bar.incomplete-format")
    )

    private val expressionEvaluator = ExpressionEvaluator(
        placeholderParser,
        this.configYml.getInt("math-cache-ttl").toLong()
    )

    // Read from whichever thread touches player data, so publication has to be guaranteed.
    @Volatile
    private var playerProfileResolver = DEFAULT_PROFILE_RESOLVER

    override fun createConfigYml(): ConfigYml? {
        LibreforgeMigration.migrateIfPresent(this, this.logger)
        LeaderboardIntervalMigration.migrate(this.dataFolder.resolve("config.yml"), this.logger)
        return ConfigYml(
            createUpdatableConfig(
                configName = "config",
                plugin = this,
                subDirectoryPath = "",
                source = javaClass,
                removeUnused = true,
                type = ConfigType.YAML,
                requiresChangesToSave = true,
                "point-names."
            )
        )
    }

    override fun handleLoad() {
        TriggerOptions.reload()

        for (category in configCategories) {
            category.copyConfigs(this)
        }
    }

    /**
     * Warn about conflicting plugins, then enable everything that requires a running server.
     *
     * Implementation notes:
     * - `PlayerUtils.registerDataKeys()`: Before anything reads the key registry, most importantly profile migration in createTasks.
     * - `profileHandler.profileWriter.onWrite = { uuid, key, value ->`: Every value change on this server reaches the profile write listeners, such as the
     *   leaderboards module's caches, on the tick it is committed.
     */
    override fun handleEnable() {
        PlayerUtils.registerDataKeys()

        this.logger.info("Scanning for conflicts...")
        val conflicts = ConflictFinder.searchForConflicts(this)
        for (conflict in conflicts) {
            this.logger.warning(conflict.conflictMessage)
        }
        if (conflicts.isNotEmpty()) {
            this.logger.warning(
                "You can fix the conflicts by either removing the conflicting plugins, " +
                        "or by asking on the support discord to have them patched!"
            )
            this.logger.warning(
                "Only remove potentially conflicting plugins if you see " +
                        "Loader Constraint Violation / LinkageError anywhere"
            )
        } else {
            this.logger.info("No conflicts found!")
        }

        ExternalCustomItemsService.registerProviders()
        ExternalCustomBlocksService.registerProviders()

        this.getProxy(FastItemStackFactoryProxy::class.java).create(ItemStack(Material.AIR)).unwrap()

        if (!Platform.current.isPaper) {
            bukkitAudiences = BukkitAudiences.create(this)
        }

        Items.registerVanillaTags()
        Blocks.registerVanillaTags()
        Entities.registerVanillaTags()


        DateClock.onEdge(DatePeriod.DAY, DateEdge.END) { element ->
            Holidays.dispatchEnds(element.toLocalDate())
            Seasons.dispatchEnds(element.toLocalDate())
        }

        DateClock.onEdge(DatePeriod.DAY, DateEdge.START) { element ->
            Holidays.dispatchStarts(element.toLocalDate())
            Seasons.dispatchStarts(element.toLocalDate())
        }

        pointsPlaceholder(this).register()
        globalPointsPlaceholder(this).register()

        LibreforgeDeprecations.registerCommands(this)

        LibreforgeDeprecations.announce(this.logger)
        hologramTracker.start()

        profileHandler.profileWriter.onWrite = { uuid, key, value ->
            profileWriteListeners.forEach { it(uuid, key, value) }
        }

        profileHandler.onLiveMigrationComplete = {
            profileMigrationListeners.forEach { it() }
        }
    }

    override fun handleReload() {
        TriggerOptions.reload()
        HolderStates.reloadSettings()

        Holidays.reload(holidaysYml)
        Seasons.reload(seasonsYml)

        registerChains(chainsYml)

        for (config in tagsYml.getSubsections("tags")) {
            Items.registerTag(CustomTag(config, this))
            Blocks.registerTag(CustomBlockTag(config, this))
            Entities.registerTag(CustomEntityTag(config, this))
        }

        for (customPlaceholder in this.placeholdersYml.getSubsections("placeholders")) {
            CustomPlaceholders.load(customPlaceholder, this)
        }

        beginCommandBatch()
        try {
            CustomCommands.clearAndUnregister()
            for (config in commandsYml.getSubsections("commands")) {
                CustomCommands.load(config, this)
            }
        } finally {
            endCommandBatch()
        }

        for (category in configCategories) {
            category.reload(this)
        }

        itemFlagDisplay.reload()

        HolderStates.resetAllStates()

        hasLoaded = true
    }

    /**
     * Shut down providers and flush player data to storage.
     */
    override fun handleDisable() {
        HolderStates.shutdownSweep()
        PlayerBossBars.removeAll()
        this.logger.info("Saving player data...")
        val start = System.currentTimeMillis()
        profileHandler.save()
        this.logger.info("Saved player data! Took ${System.currentTimeMillis() - start}ms")
        bukkitAudiences?.close()

        hologramTracker.shutdown()
    }

    /**
     * Start the collated runnable, and check recipe batching if no profile migration is pending.
     *
     * Implementation notes:
     * - `HolderStates.start()`: Applies everything marked on holder states, at the start of every tick.
     */
    override fun createTasks() {
        CollatedRunnable(this)

        dispatchedTriggerFactory.startTicking()

        HolderStates.start()

        DateClock.start()

        persistentActionBarTicker.startAll()
        experienceBarTicker.startAll()

        scheduler.global().runTimer(BOSS_BAR_EXPIRY_TICKS, BOSS_BAR_EXPIRY_TICKS) { PlayerBossBars.removeExpired() }

        hologramTracker.createTasks()

        if (!profileHandler.migrateIfNecessary()) {
            profileHandler.profileWriter.startTickingAutosave()
            profileHandler.profileWriter.startTickingSaves()
            profileHandler.startSyncIfEnabled()
            profileHandler.backfillIfNecessary()
        }

        val displayFrameTtl = this.configYml.getInt("display-frame-ttl").toLong()

        this.scheduler.global().runTimer(displayFrameTtl, displayFrameTtl) {
            getProxy(PacketHandlerProxy::class.java).clearDisplayFrames()
        }

        val refreshInterval = this.configYml.getInt("display-refresh-interval").toLong()

        if (refreshInterval > 0) {
            displayRefresher.startPeriodicRefresh(refreshInterval)
        }
    }

    /**
     * Register custom content from other plugins, once every plugin has loaded.
     */
    override fun handleAfterLoad() {
        ExternalCustomItemsService.registerAllItems()
        ExternalCustomBlocksService.registerAllBlocks()
        ExternalCustomEntitiesService.registerAllEntities()
        ExternalShopService.registerEcoProvider()
    }

    override fun getExternalProviderLoaders(): List<ExternalProviderLoader> {
        return listOf(
            @IntegrationInfo(description = "Placeholders everywhere in eco plugins")
            ExternalProviderLoader("PlaceholderAPI") { PlaceholderProviderPAPI() }
        )
    }

    /**
     * Get the listeners to register, including the paper or bridge specific variants.
     *
     * @return The listeners.
     */
    override fun loadListeners(): List<Listener> {
        val playerPlacedMarkers = PlayerPlacedMarkers(this)

        val listeners = mutableListOf(
            ArmorListener(),
            EntityDeathByEntityListeners(this),
            ArrowDataListener(this),
            ArmorChangeEventListeners(this),
            ProfileLoadListener(this, profileHandler),
            PlayerBlockListener(this, playerPlacedMarkers),
            BlockDestroyListener(playerPlacedMarkers),
            BonemealedBlocks,
            ServerLocking,
            OutdatedPlugins,
            PlayerHealthPatch,
            UnenchantablePatch,
            UngrindablePatch,
            SpiderClimbing,
            UnconsumablePatch,
            persistentActionBarTicker,
            experienceBarTicker,
            PlayerBossBars,
            EffectDataFixer,
            ItemRefreshListener,
            SpawnerMobListener,
            DamageTypes
        )

        listeners += HolderLifecycle.listeners()

        if (Platform.current.isPaper) {
            listeners.add(PlayerJumpListenersPaper())
            listeners.add(NaturalExpGainListenersPaper())
            listeners.add(ArmorListenerPaper())
            listeners.add(this.getProxy(ThrownTridentProxy::class.java).getListener())
        } else {
            listeners.add(PlayerJumpListenersSpigot())
            listeners.add(NaturalExpGainListenersSpigot())
        }

        return listeners
    }

    /**
     * Get the packet listeners to register, including those provided by the NMS proxy.
     *
     * @return The packet listeners.
     */
    override fun loadPacketListeners(): List<PacketListener> {
        val packetListeners = this.getProxy(PacketHandlerProxy::class.java).getPacketListeners(this)

        if (!Platform.current.isPaper) {
            return packetListeners
        }

        return packetListeners + this.getProxy(ThrownTridentProxy::class.java).getPacketListener()
    }

    override fun loadPluginCommands(): List<EcoCommand> {
        return listOf(
            ecoCommand()
        )
    }

    override fun loadDisplayModules(): List<DisplayModule> {
        return listOf(
            itemFlagDisplay
        )
    }

    /**
     * The return type must stay the [Scheduler] interface, and must stay explicit.
     *
     * [EcoSchedulerFolia] names Folia types, which are absent on Spigot. The JVM verifier
     * does not check assignability to an interface, so neither branch forces that class to
     * be resolved here; it is loaded only when its constructor actually runs, which happens
     * only on Folia. Narrowing this to a concrete type would make Spigot resolve it at
     * verification and every Spigot server would die at startup with NoClassDefFoundError.
     */
    override fun createScheduler(plugin: EcoPlugin): Scheduler =
        if (Platform.current.isFolia) {
            EcoSchedulerFolia(plugin)
        } else {
            EcoSchedulerBukkit(plugin)
        }

    override fun createEventManager(plugin: EcoPlugin) =
        EcoEventManager(plugin)

    override fun createNamespacedKeyFactory(plugin: EcoPlugin) =
        EcoNamespacedKeyFactory(plugin)

    override fun createMetadataValueFactory(plugin: EcoPlugin) =
        EcoMetadataValueFactory(plugin)

    override fun createConfigHandler(plugin: EcoPlugin) =
        SimpleConfigHandler()

    override fun createLogger(plugin: EcoPlugin) =
        EcoLogger(plugin)

    override fun getNOOPLogger() =
        NOOPLogger

    override fun createPAPIIntegration(plugin: EcoPlugin) {
        PAPIExpansion(plugin)

        if (plugin == this) {
            PAPIExpansion(plugin, LibreforgeDeprecations.PLACEHOLDER_PREFIX)
        }
    }

    override fun getEcoPlugin(): EcoPlugin =
        this

    override fun createConfig(contents: String, type: ConfigType) =
        EcoConfigSection(type, type.toMap(contents))

    override fun createConfig(values: Map<String, Any?>, type: ConfigType) =
        EcoConfigSection(type, values)

    override fun createLoadableConfig(
        configName: String,
        plugin: PluginLike,
        subDirectoryPath: String,
        source: Class<*>,
        type: ConfigType,
        requiresChangesToSave: Boolean
    ) = EcoLoadableConfig(
        type,
        configName,
        plugin,
        subDirectoryPath,
        source,
        requiresChangesToSave
    )

    /**
     * eco's own lang.yml is what tells an existing server apart from a new one.
     */
    override fun createLangConfig(plugin: EcoPlugin): LoadableConfig {
        val migrated = LangFiles.migrate(plugin.dataFolder, plugin.logger)

        if (plugin === this && migrated) {
            this.configYml["language"] = LangFiles.EXISTING
            this.configYml.save()
        }

        LangFiles.sync(plugin, JarLangSource.open(plugin.file, plugin.logger))

        return LangFiles.select(plugin, this.configYml.getStringOrNull("language"), migrated)
    }

    override fun createUpdatableConfig(
        configName: String,
        plugin: PluginLike,
        subDirectoryPath: String,
        source: Class<*>,
        removeUnused: Boolean,
        type: ConfigType,
        requiresChangesToSave: Boolean,
        vararg updateBlacklist: String
    ) = EcoUpdatableConfig(
        type,
        configName,
        plugin,
        subDirectoryPath,
        source,
        removeUnused,
        requiresChangesToSave,
        *updateBlacklist
    )

    override fun wrapConfigurationSection(config: ConfigurationSection): Config =
        createConfig(emptyMap(), ConfigType.YAML).apply {
            for (key in config.getKeys(true)) {
                set(path = key, obj = config.get(key))
            }
        }

    override fun getPersistentDataKeys() =
        KeyRegistry.getRegisteredKeys()

    override fun registerPersistentKey(key: PersistentDataKey<*>) {
        KeyRegistry.registerKey(key)
    }

    /**
     * Implementation notes:
     * - `if (plugin == this)`: Prevent self-cleaning
     */
    override fun clean(plugin: EcoPlugin) {
        if (plugin == this) {
            return
        }

        if (plugin.proxyPackage.isNotEmpty()) {
            val factory = checkNotNull(plugin.proxyFactory) as EcoProxyFactory
            factory.clean()
        }

        loadedEcoPlugins.remove(plugin.name.lowercase())

        persistentActionBars.unregisterAll(plugin)
        experienceBars.unregisterAll(plugin)
        ThrownTridents.unregisterModelProvider(plugin)

        for (customItem in Items.getCustomItems()) {
            if (customItem.getKey().namespace.equals(plugin.name.lowercase(), ignoreCase = true)) {
                Items.removeCustom(customItem.getKey())
            }
        }

        for (customBlock in Blocks.getCustomBlocks()) {
            if (customBlock.getKey().namespace.equals(plugin.name.lowercase(), ignoreCase = true)) {
                Blocks.removeCustom(customBlock.getKey())
            }
        }

        val classLoader = plugin::class.java.classLoader

        if (classLoader is URLClassLoader) {
            classLoader.close()
        }
    }

    override fun createProxyFactory(plugin: EcoPlugin) =
        EcoProxyFactory(plugin)

    override fun addNewPlugin(plugin: EcoPlugin) {
        loadedEcoPlugins[plugin.name.lowercase()] = plugin
        loadedEcoPlugins[plugin.getID()] = plugin

        if (plugin == this) {
            loadedEcoPlugins[LibreforgeDeprecations.PLACEHOLDER_PREFIX] = plugin
        }
    }

    override fun registerOutdatedPlugin(pluginName: String, requiredVersion: Version) {
        OutdatedPlugins.register(pluginName, requiredVersion)
    }

    override fun getLoadedPlugins(): List<String> =
        loadedEcoPlugins.keys.toList()

    override fun getPluginByName(name: String): EcoPlugin? =
        loadedEcoPlugins[name.lowercase()]

    override fun registerBStats(plugin: EcoPlugin) {
        MetricHandler.createMetrics(plugin)
    }

    override fun getAdventure() =
        bukkitAudiences

    override fun getServerProfile() =
        profileHandler.getServerProfile()

    override fun getBookkeeping() =
        profileHandler.bookkeeping

    override fun loadPlayerProfile(uuid: UUID) =
        profileHandler.getPlayerProfile(uuid)

    override fun getSavedProfileUUIDs(): Set<UUID> =
        profileHandler.defaultHandler.run {
            awaitSubmittedWrites()
            getSavedUUIDs() - serverProfileUUID
        }

    override fun runWithTransientProfile(uuid: UUID, action: Runnable) {
        profileHandler.runWithTransientProfile(uuid, action)
    }

    override fun <T> readAllProfileValues(
        uuids: Set<UUID>,
        key: PersistentDataKey<T>
    ): Map<UUID, T> {
        val handler = if (key.isSavedLocally) {
            profileHandler.localHandler
        } else {
            profileHandler.defaultHandler
        }

        handler.awaitSubmittedWrites()

        return handler.readAll(uuids, key)
    }

    /**
     * Implementation notes:
     * - `val (local, default) = keys.partition { it.isSavedLocally }`: Split by storage location: a locally-saved key lives in the YAML handler rather than the
     *   configured one, so batching them together would read the wrong store for half of them.
     */
    override fun readAllProfileValuesForKeys(
        uuids: Set<UUID>,
        keys: Collection<PersistentDataKey<*>>
    ): Map<PersistentDataKey<*>, Map<UUID, Any>> {
        val (local, default) = keys.partition { it.isSavedLocally }

        val values = HashMap<PersistentDataKey<*>, Map<UUID, Any>>(keys.size)

        if (local.isNotEmpty()) {
            profileHandler.localHandler.awaitSubmittedWrites()
            values.putAll(profileHandler.localHandler.readAllKeys(uuids, local))
        }

        if (default.isNotEmpty()) {
            profileHandler.defaultHandler.awaitSubmittedWrites()
            values.putAll(profileHandler.defaultHandler.readAllKeys(uuids, default))
        }

        return values
    }

    /**
     * Implementation notes:
     * - `profileHandler.ensureMigrated(uuid)`: A profile with anything stored counts as migrated, so storing a value before the
     *   rest has been carried out of data.yml would leave the rest behind.
     */
    override fun replaceProfileValue(
        uuid: UUID,
        key: PersistentDataKey<String>,
        expected: String?,
        value: String?
    ): Boolean {
        profileHandler.ensureMigrated(uuid)

        val handler = if (key.isSavedLocally) profileHandler.localHandler else profileHandler.defaultHandler
        return handler.replace(uuid, key, expected, value)
    }

    override fun addProfileWriteListener(listener: (UUID, PersistentDataKey<*>, Any) -> Unit) {
        profileWriteListeners += listener
    }

    override fun isMigratingProfiles(): Boolean = profileHandler.liveMigration != null

    override fun onProfileMigrationComplete(action: () -> Unit) {
        profileMigrationListeners += action
    }

    override fun registerPersistentActionBar(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ActionBarProvider
    ): PersistentActionBar = persistentActionBars.register(plugin, id, priority, provider)

    override fun refreshPersistentActionBar(player: Player) {
        persistentActionBars.refresh(player)
    }

    override fun registerExperienceBar(
        plugin: EcoPlugin,
        id: String,
        priority: Int,
        provider: ExperienceBarProvider
    ): ExperienceBar = experienceBars.register(plugin, id, priority, provider)

    override fun refreshExperienceBar(player: Player) {
        experienceBars.update(player)
    }

    /**
     * Implementation notes:
     * - `PlayerProfileResolver { player ->`: Wrapped rather than stored bare so every profile a player resolves to is recorded and
     *   can be unloaded when they leave. Only wrapped when a resolver is actually set, so the
     *   default path stays a plain UUID read.
     */
    override fun setPlayerProfileResolver(resolver: PlayerProfileResolver?) {
        playerProfileResolver = if (resolver == null) {
            DEFAULT_PROFILE_RESOLVER
        } else {
            PlayerProfileResolver { player ->
                val profile = resolver.resolve(player)
                profileHandler.trackResolvedProfile(player.uniqueId, profile)
                profile
            }
        }
    }

    override fun getPlayerProfileResolver() = playerProfileResolver

    override fun createNamespacedKey(namespace: String, key: String) =
        NamespacedKey(namespace, key)

    override fun getProps(existing: PluginProps?, plugin: Class<out EcoPlugin>) =
        existing ?: EcoPropsParser.parseForPlugin(plugin)

    override fun formatMiniMessage(message: String) =
        getProxy(MiniMessageTranslatorProxy::class.java).format(message)

    override fun getDisplayRecorder(): DisplayRecorder =
        getProxy(DisplayRecordsProxy::class.java)

    override fun requestDisplayRefresh() {
        displayRefresher.request()
    }

    override fun evaluate(expression: String, context: PlaceholderContext) =
        expressionEvaluator.evaluate(expression, context)

    override fun createExpressionEnvironment() =
        EcoExpressionEnvironmentBuilder()

    override fun showWaypoint(viewer: Player, id: UUID, location: Location, color: Int?) {
        this.getProxy(WaypointHandlerProxy::class.java).showWaypoint(viewer, id, location, color)
    }

    override fun hideWaypoint(viewer: Player, id: UUID) {
        this.getProxy(WaypointHandlerProxy::class.java).hideWaypoint(viewer, id)
    }

    override fun translatePlaceholders(text: String, context: PlaceholderContext) =
        placeholderParser.translatePlacholders(text, context)

    override fun translateExpressions(text: String, context: PlaceholderContext) =
        placeholderParser.translateExpressions(text, context)

    override fun getPlaceholderValue(plugin: EcoPlugin?, args: String, context: PlaceholderContext) =
        placeholderParser.getPlaceholderResult(plugin, args, context)

    override fun setClientsideDisplayName(entity: LivingEntity, player: Player, name: Component, visible: Boolean) {
        this.getProxy(DisplayNameProxy::class.java).setClientsideDisplayName(entity, player, name, visible)
    }

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SimplePie("data_handler") { profileHandler.defaultHandler.getID() },
        EcoMetricsChart.SingleLine("loaded_eco_plugins") {
            loadedEcoPlugins.values.distinct().size
        },
        integrationsChart<AntigriefProvider>("antigrief_integrations"),
        integrationsChart<CustomItemsProvider>("custom_item_integrations"),
        integrationsChart<AnticheatProvider>("anticheat_integrations"),
        EcoMetricsChart.SingleLine("total_conditions") { Conditions.values().size },
        EcoMetricsChart.SingleLine("total_effects") { Effects.values().size },
        EcoMetricsChart.SingleLine("total_triggers") { Triggers.values().size },
        EcoMetricsChart.SingleLine("total_filters") { Filters.values().size },
        EcoMetricsChart.SingleLine("total_mutators") { Mutators.values().size },
        EcoMetricsChart.SingleLine("loaded_libreforge_plugins") { Plugins.values().size }
    )

    private inline fun <reified T> integrationsChart(id: String) =
        EcoMetricsChart.AdvancedPie(id) {
            externalProviderManager.getLoaded()
                .filterKeys { it is T }
                .values
                .associateWith { 1 }
                .ifEmpty { null }
        }
}
