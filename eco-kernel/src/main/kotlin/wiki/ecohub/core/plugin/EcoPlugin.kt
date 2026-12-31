package wiki.ecohub.core.plugin

import com.google.common.base.Preconditions
import com.google.common.collect.ImmutableList
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.World
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.metadata.FixedMetadataValue
import org.bukkit.plugin.java.JavaPlugin
import org.jetbrains.annotations.ApiStatus
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.config.file.ConfigHandler
import wiki.ecohub.config.lang.LangOverrides
import wiki.ecohub.config.lang.LangYml
import wiki.ecohub.config.readConfig
import wiki.ecohub.core.Eco
import wiki.ecohub.core.Version
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.event.EventManager
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.core.extension.ModulesManager
import wiki.ecohub.core.nms.ProxyFactory
import wiki.ecohub.core.platform.MetadataValueFactory
import wiki.ecohub.core.platform.NamespacedKeyFactory
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.OutdatedEcoVersionError
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.core.plugin.startup.SpigotClassLookup
import wiki.ecohub.core.plugin.startup.UpdateChecker
import wiki.ecohub.core.price.Prices
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.core.registry.Registry
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.provider.DisabledIntegrations
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.text.containsIgnoreCase
import wiki.ecohub.util.attempt
import java.io.File
import java.util.Collections
import java.util.Objects
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Level
import java.util.logging.Logger

/**
 * EcoPlugin is the base plugin class for eco-based plugins.
 *
 * It functions as a replacement for [JavaPlugin].
 *
 * EcoPlugin is a lot more powerful than [JavaPlugin] and
 * contains many methods to reduce boilerplate code and reduce
 * plugin complexity.
 *
 * It is recommended to view the source code for this class to
 * gain a better understanding of how it works.
 *
 * **Lifecycle**
 *
 * The bukkit lifecycle methods ([onLoad], [onEnable], [onDisable])
 * are final. Subclasses hook into the lifecycle by overriding the `handle` methods
 * instead, or by registering tasks with [onLoad], [onEnable],
 * and so on. The order is:
 *
 * 1. The constructor: props are read (and passed through [mutateProps]),
 *    lang.yml and config.yml are created, and the minimum eco version is checked.
 *    For eco itself, the modules bundled in the plugin jars are also installed and
 *    their classes shared, so plugins created after eco can use them.
 * 2. [onLoad]: [handleLoad] runs, then modules and extensions are loaded.
 * 3. [onEnable]: providers from [getExternalProviderLoaders] are loaded, the update
 *    checker and bStats are started, [Prerequisite]s are updated, listeners
 *    from [loadListeners] and [loadPacketListeners] are registered, commands
 *    from [loadPluginCommands] are registered, [handleEnable] runs, and then
 *    modules and extensions are enabled.
 * 4. One tick later: a preliminary [reload] (without cancelling tasks) to
 *    resolve load order issues.
 * 5. Two ticks after enable: [afterLoad], which registers the display modules from
 *    [createDisplayModule] and [loadDisplayModules], runs
 *    [handleAfterLoad], runs the after load stage of modules and extensions, and then
 *    performs a full [reload].
 * 6. [reload] (whenever called): configs are updated, tasks are cancelled,
 *    [handleReload] runs, then modules and extensions are reloaded, then [createTasks]
 *    runs, then external providers schedule their tasks, then modules and extensions
 *    create their tasks.
 * 7. [onDisable]: extensions and then modules are disabled, external providers are unloaded, listeners
 *    are unregistered, tasks are cancelled, [handleDisable] runs, and eco cleans up the
 *    plugin.
 *
 * Each lifecycle stage runs the tasks registered at [LifecyclePosition.START] first,
 * then the `handle` method, then the tasks registered at [LifecyclePosition.END].
 * Exceptions thrown by any of them are caught and logged rather than propagated.
 *
 * **IMPORTANT: When reloading a plugin, all runnables / tasks will
 * be cancelled.**
 *
 * @constructor Create a new plugin.
 *
 * Reads (or generates) the props, passes them through [mutateProps],
 * creates the plugin's scheduler, factories, and loaders, then creates lang.yml and
 * config.yml, and finally checks that the running version of eco is new enough.
 *
 * @param pluginProps The props. If left null, it will read from eco.yml.
 * @throws OutdatedEcoVersionError If the running version of eco is older than the version
 *                                 the plugin requires.
 */
@Suppress("unused", "DEPRECATION")
open class EcoPlugin protected constructor(
    pluginProps: PluginProps?
) : PluginLifecycle(), PluginLike, Registrable {
    /**
     * Loaded providers.
     */
    open val loadedIntegrations: MutableSet<String> = Collections.synchronizedSet(HashSet())

    /**
     * The display module for the plugin.
     *
     * Never assigned; retained only so that [getDisplayModule] keeps compiling.
     */
    @Deprecated("Plugins can now have multiple display modules.")
    private val legacyDisplayModule: DisplayModule? = null

    /**
     * The display modules for the plugin, populated in [afterLoad].
     */
    private val displayModuleList: MutableList<DisplayModule> = CopyOnWriteArrayList()

    /**
     * If the server is running an outdated version of the plugin.
     */
    private var outdated = false

    /**
     * The properties (eco.yml).
     */
    val props: PluginProps

    /**
     * The slug of the plugin's EcoHub page, or null to not check for updates.
     */
    open val ecoHubId: String?
        get() = this.props.ecoHubId

    /**
     * The resource ID, which has no effect.
     */
    @Deprecated("This has no effect, updates are checked on EcoHub. Use ecohub-id in eco.yml instead.")
    @get:ApiStatus.ScheduledForRemoval(inVersion = "2028.01")
    @Suppress("DEPRECATION")
    open val resourceId: Int
        get() = this.props.resourceId

    /**
     * The bStats ID.
     */
    open val bStatsId: Int
        get() = this.props.bStatsId

    /**
     * The plugin color (uses legacy formatting).
     */
    open val color: String
        get() = this.props.color

    /**
     * The proxy factory, or null if the plugin has no proxy package configured.
     */
    val proxyFactory: ProxyFactory?

    /**
     * The logger for the plugin.
     */
    private val pluginLogger: Logger

    /**
     * The plugin scheduler.
     */
    val scheduler: Scheduler

    /**
     * The plugin Event Manager.
     */
    val eventManager: EventManager

    /**
     * The factory to produce [NamespacedKey]s.
     */
    val namespacedKeyFactory: NamespacedKeyFactory

    /**
     * The factory to produce [FixedMetadataValue]s.
     */
    val metadataValueFactory: MetadataValueFactory


    /**
     * The command named after the plugin, which extensions add subcommands to, or null if it has none.
     */
    @Volatile
    internal var mainCommand: EcoCommand? = null
        private set

    /**
     * The plugin's extensions.
     *
     * @see Extension
     */
    val extensions: ExtensionManager

    /**
     * The plugin's modules: extensions bundled inside eco plugins, which run before
     * [extensions] at every stage.
     *
     * @see ModulesManager
     */
    val modules: ExtensionManager

    /**
     * The handler class for updatable classes.
     */
    private val configHandler: ConfigHandler

    /**
     * Config.yml.
     */
    val configYml: ConfigYml

    /**
     * Lang.yml.
     */
    val langYml: LangYml

    /**
     * Implementation notes:
     * - `if (Eco.Instance.get() == null && this is Eco)`: Eco must be initialized before any plugin's constructors
     *   are called, as the constructors call Eco#get().
     *
     *   EcoSpigotPlugin is both the plugin and the Eco implementation,
     *   so it sets itself as the instance here, before anything else runs.
     * - `Eco.Instance.set(this)`: This code is only ever called by EcoSpigotPlugin
     *   as it's the first plugin to load, and it's an instance of eco.
     *
     *   Any other plugins will never call this code as eco will have already
     *   been initialized.
     * - `val runningVersion = Version(Eco.get().getEcoPlugin().description.vers...`: The minimum eco version check was moved here because it's very common
     *   to add a lot of code in the constructor of plugins; meaning that the plugin
     *   can throw errors without it being obvious to the user that the reason is that
     *   they have an outdated version of eco installed.
     * - `var requiredVersion = Version(this.getMinimumEcoVersion())`: Support for both legacy and new props configuration
     * - `Eco.get().registerOutdatedPlugin(this.name, requiredVersion)`: Registered with eco before throwing so that eco can decide what to do about the
     *   server as a whole: a plugin that fails to load here is still installed, so its
     *   items and data are left unregistered for the entire session, which lets other
     *   plugins strip or overwrite them.
     */
    init {
        if (Eco.Instance.get() == null && this is Eco) {
            Eco.Instance.set(this)
        }

        assert(Eco.Instance.get() != null)

        SpigotClassLookup.preferEco()

        val generatedProps = Eco.get().getProps(pluginProps, this.javaClass)
        generatedProps.validate()
        val props = this.mutateProps(generatedProps)
        props.validate()

        this.props = props

        this.proxyFactory = if (this.props.proxyPackage.equals("", ignoreCase = true)) null else Eco.get().createProxyFactory(this)
        this.pluginLogger = Eco.get().createLogger(this)

        this.logger.info("Initializing " + this.color + this.name)

        this.scheduler = Eco.get().createScheduler(this)
        this.eventManager = Eco.get().createEventManager(this)
        this.namespacedKeyFactory = Eco.get().createNamespacedKeyFactory(this)
        this.metadataValueFactory = Eco.get().createMetadataValueFactory(this)
        this.extensions = ExtensionManager(this, File(this.dataFolder, "extensions"))
        this.modules = ExtensionManager(this, File(this.dataFolder, "modules"), "module")
        this.configHandler = Eco.get().createConfigHandler(this)

        if (this.loadsConfigBeforeLang()) {
            this.configYml = checkNotNull(this.createConfigYml())
            this.langYml = checkNotNull(this.createLangYml())
        } else {
            this.langYml = checkNotNull(this.createLangYml())

            if (!this.langYml.isValid()) {
                this.logger.warning("Notify plugin authors " + this.description.authors.joinToString(", ") + " that")
                this.logger.warning("they are missing crucial lang.yml keys! They can be found")
                this.logger.warning("in the LangYml class.")
            }

            this.configYml = checkNotNull(this.createConfigYml())
        }

        LangOverrides.apply(this)

        if (this is Eco) {
            ModulesManager(this).load()
            this.modules.prepareClassLoaders()
        }

        Eco.get().addNewPlugin(this)

        val runningVersion = Version(Eco.get().getEcoPlugin().description.version)

        var requiredVersion = Version(this.getMinimumEcoVersion())
        if (this.props.ecoApiVersion > requiredVersion) {
            requiredVersion = this.props.ecoApiVersion
        }

        if (!runningVersion.isAtLeast(requiredVersion)) {
            this.logger.severe("You are running an outdated version of eco!")
            this.logger.severe("You must be on at least $requiredVersion")
            this.logger.severe("Download the newest version here:")
            this.logger.severe("https://ecohub.wiki/resources/eco")

            Eco.get().registerOutdatedPlugin(this.name, requiredVersion)

            throw OutdatedEcoVersionError("This plugin requires at least eco version $requiredVersion to run.")
        }
    }

    /**
     * Create a new plugin.
     *
     * Will read from eco.yml (like plugin.yml) to fetch values that would otherwise be passed
     * into the constructor. If no eco.yml is present, the plugin will load without proxy
     * support, with no update-checker or bStats, and with the color white.
     */
    protected constructor() : this(null as PluginProps?)

    /**
     * Create a new plugin without proxy support, update checks, or bStats.
     *
     * @param color The color.
     */
    @Deprecated("Use eco.yml instead.")
    protected constructor(color: String) : this("", color)

    /**
     * Create a new plugin without update checks or bStats.
     *
     * @param proxyPackage The package where proxy implementations are stored.
     * @param color        The color of the plugin (used in messages, using standard formatting)
     */
    @Deprecated("Use eco.yml instead.")
    protected constructor(
        proxyPackage: String,
        color: String
    ) : this(0, 0, proxyPackage, color)

    /**
     * Create a new plugin without proxy support.
     *
     * @param resourceId The resource ID, which has no effect.
     * @param bStatsId   The bStats resource ID for the plugin.
     * @param color      The color of the plugin (used in messages, using standard formatting)
     */
    @Deprecated("Use eco.yml instead.")
    protected constructor(
        resourceId: Int,
        bStatsId: Int,
        color: String
    ) : this(resourceId, bStatsId, "", color)

    /**
     * Create a new plugin.
     *
     * @param resourceId   The resource ID, which has no effect.
     * @param bStatsId     The bStats resource ID for the plugin.
     * @param proxyPackage The package where proxy implementations are stored.
     * @param color        The color of the plugin (used in messages, using standard formatting)
     */
    @Deprecated("Use eco.yml instead.")
    protected constructor(
        resourceId: Int,
        bStatsId: Int,
        proxyPackage: String,
        color: String
    ) : this(PluginProps.createSimple(resourceId, bStatsId, proxyPackage, color))

    /**
     * Get if config.yml should be loaded before lang.yml.
     *
     * eco's config.yml holds the language every plugin's lang is selected
     * by, so eco has to load it before its own lang.
     *
     * @return If config.yml should be loaded first.
     */
    private fun loadsConfigBeforeLang(): Boolean = this is Eco

    /**
     * Default code to be executed on plugin enable.
     *
     * Implementation notes:
     * - `this.scheduler.global().runLater(`: Run preliminary reload to resolve load order issues
     */
    final override fun onEnable() {
        super.onEnable()

        this.logger.info("Loading " + this.color + this.name)

        val ecoHubId = this.ecoHubId
        if (ecoHubId != null && !Eco.get().getEcoPlugin().configYml.getBool("no-update-checker")) {
            UpdateChecker(this).getVersion { version ->
                val currentVersion = Version(this.description.version)
                val mostRecentVersion = Version(version)
                if (!(currentVersion > mostRecentVersion || currentVersion == mostRecentVersion)) {
                    this.outdated = true
                    this.logger.warning(this.name + " is out of date! (Version " + this.description.version + ")")
                    this.logger.warning("The newest version is $version")
                    this.logger.warning("Download the new version here: https://ecohub.wiki/resources/$ecoHubId")
                }
            }
        }

        if (this.bStatsId != 0) {
            Eco.get().registerBStats(this)
        }

        val enabledPlugins = Bukkit.getPluginManager().plugins.map { it.name }.map { it.lowercase() }.toSet()

        if (enabledPlugins.contains("PlaceholderAPI".lowercase()) && !DisabledIntegrations.isDisabled("PlaceholderAPI")) {
            Eco.get().createPAPIIntegration(this)
        }

        this.loadedIntegrations.addAll(this.externalProviderManager.getLoaded().values)

        this.loadedIntegrations.removeIf { it.equals(this.name, ignoreCase = true) }

        if (this.loadedIntegrations.isNotEmpty()) {
            this.logger.info(
                "Loaded providers (" + this.loadedIntegrations.size + "): " +
                    this.loadedIntegrations.joinToString(", ")
            )
        }

        Prerequisite.update()

        this.loadListeners().forEach { this.eventManager.registerListener(it) }
        this.loadPacketListeners().forEach { this.eventManager.registerPacketListener(it) }

        Eco.get().beginCommandBatch()
        try {
            val commands = this.loadPluginCommands()
            this.mainCommand = commands.firstOrNull { it.isNamed(this.name) }
            commands.forEach { it.register() }
        } finally {
            Eco.get().endCommandBatch()
        }

        this.scheduler.global().runLater({
            this.externalProviderManager.unloadDisabled()
            this.reload(false)
        }, 1)

        this.scheduler.global().runLater({ this.afterLoad() }, 2)

        if (Prices.allLoadedFactories().isNotEmpty()) {
            this.logger.info(
                "Loaded price factories (" + Prices.allLoadedFactories().size + "): " +
                    Prices.allLoadedFactories().joinToString(", ")
            )
        }

        this.enableTasks.run(this.logger) { this.handleEnable() }

        this.modules.enable()
        this.extensions.enable()
    }

    /**
     * Default code to be executed on plugin disable.
     *
     * Extensions and modules are disabled before the super call, which unloads external providers, so what they
     * build on is still loaded.
     */
    final override fun onDisable() {
        this.extensions.disable()
        this.modules.disable()

        super.onDisable()

        this.eventManager.unregisterAllListeners()
        this.scheduler.cancelAll()

        this.disableTasks.run(this.logger) { this.handleDisable() }

        this.logger.info("Cleaning up...")
        Eco.get().clean(this)

        this.extensions.close()
        this.modules.close()
    }

    /**
     * Default code to be executed on plugin load.
     */
    final override fun onLoad() {
        super<PluginLifecycle>.onLoad()

        this.loadTasks.run(this.logger) { this.handleLoad() }

        this.modules.load()
        this.extensions.load()
    }

    /**
     * Default code to be executed after the server is up.
     *
     * Scheduled automatically two ticks after [onEnable]. This registers the plugin's
     * display modules, runs [handleAfterLoad], and then performs a full
     * [reload].
     */
    fun afterLoad() {
        val module = createDisplayModule()
        if (module != null) {
            Display.registerDisplayModule(module)
            this.displayModuleList.add(module)
        }

        for (displayModule in this.loadDisplayModules()) {
            Display.registerDisplayModule(displayModule)
            this.displayModuleList.add(displayModule)
        }

        if (!Platform.current.isPaper) {
            this.logger.severe("")
            this.logger.severe("----------------------------")
            this.logger.severe("")
            this.logger.severe("You don't seem to be running paper!")
            this.logger.severe("Paper is strongly recommended for all servers,")
            this.logger.severe("and many features may not function properly without it")
            this.logger.severe("Download Paper from https://papermc.io")
            this.logger.severe("It's a drop-in replacement for Spigot, so it's easy to switch.")
            this.logger.severe("")
            this.logger.severe("----------------------------")
            this.logger.severe("")
        }

        this.afterLoadTasks.run(this.logger) { this.handleAfterLoad() }

        this.modules.afterLoad()
        this.extensions.afterLoad()

        this.reload()

        this.logger.info("Loaded " + this.props.color + this.name)
    }

    /**
     * Reload the plugin.
     */
    fun reload() {
        this.reload(true)
    }

    /**
     * Reload the plugin.
     *
     * Updates all configs, optionally cancels all running tasks, runs the reload lifecycle
     * ([handleReload]), and then reloads modules and extensions. The
     * [createTasks] lifecycle is only run when `cancelTasks` is true, as
     * otherwise the existing tasks are still running. Finally, displayed items are sent to
     * players again.
     *
     * Implementation notes:
     * - `Eco.get().beginCommandBatch()`: Coalesce command (un)registrations made during reload (e.g. config-defined
     *   commands) into a single sync. Syncing per command fires overlapping async
     *   command tree sends, which race with the next mutation and throw CMEs.
     *
     * @param cancelTasks If tasks should be cancelled.
     */
    fun reload(cancelTasks: Boolean) {
        this.getConfigHandler().updateConfigs()
        LangOverrides.apply(this)

        if (cancelTasks) {
            this.scheduler.cancelAll()
        }

        Eco.get().beginCommandBatch()
        try {
            this.reloadTasks.run(this.logger) { this.handleReload() }
            this.modules.reload()
            this.extensions.reload()

            if (cancelTasks) {
                this.creationTasks.run(this.logger) { this.createTasks() }
                this.externalProviderManager.createTasks(this.scheduler)
                this.modules.createTasks()
                this.extensions.createTasks()
            }
        } finally {
            Eco.get().endCommandBatch()
        }

        Eco.get().requestDisplayRefresh()
    }

    /**
     * Reload the plugin and return the time taken to reload.
     *
     * @return The time taken, in milliseconds.
     */
    fun reloadWithTime(): Long = reloadWithTime(true)

    /**
     * Reload the plugin and return the time taken to reload.
     *
     * @param cancelTasks If tasks should be cancelled.
     * @return The time taken, in milliseconds.
     */
    fun reloadWithTime(cancelTasks: Boolean): Long {
        val startTime = System.currentTimeMillis()

        this.reload(cancelTasks)

        return System.currentTimeMillis() - startTime
    }

    override fun isProviderDisabled(pluginName: String): Boolean = DisabledIntegrations.isDisabled(pluginName)

    /**
     * Useful for custom LangYml implementations.
     *
     * Called from the constructor.
     *
     * Override if needed.
     *
     * @return lang.yml, or null if it could not be loaded, in which case the plugin
     *         is disabled.
     */
    protected open fun createLangYml(): LangYml? {
        return attempt { LangYml(this) }
            .onFailure { disableAfterFailedLoad("lang.yml", it) }
            .getOrNull()
    }

    /**
     * Useful for custom ConfigYml implementations.
     *
     * Called from the constructor.
     *
     * Override if needed.
     *
     * @return config.yml, or null if it could not be loaded, in which case the plugin
     *         is disabled.
     */
    protected open fun createConfigYml(): ConfigYml? {
        return attempt { ConfigYml(this) }
            .onFailure { disableAfterFailedLoad("config.yml", it) }
            .getOrNull()
    }

    private fun disableAfterFailedLoad(fileName: String, failure: Throwable) {
        this.logger.severe("Failed to load $fileName!")
        this.logger.log(Level.SEVERE, "For the developer of this plugin: make sure you have a $fileName", failure)
        Bukkit.getPluginManager().disablePlugin(this)
    }

    /**
     * Create the display module for the plugin.
     *
     * Called once, from [afterLoad]. Any non-null module returned is registered
     * with [Display] and added to [displayModules].
     *
     * @return The display module, or null if the plugin has none. The default
     *         implementation always returns null.
     */
    @Deprecated("Use loadDisplayModules instead.")
    protected open fun createDisplayModule(): DisplayModule? {
        Preconditions.checkArgument(this.getDisplayModule() == null, "Display module exists!")

        return null
    }

    /**
     * Get the minimum version of eco to use the plugin.
     *
     * @return The version.
     */
    @Deprecated("Use PluginProps.ecoApiVersion instead, configure in eco.yml as eco-api-version.")
    open fun getMinimumEcoVersion(): String = this.props.ecoApiVersion.toString()

    /**
     * Get the plugin's logger.
     *
     * @return The logger.
     */
    override fun getLogger(): Logger = pluginLogger

    /**
     * Get a proxy.
     *
     * @param T          The proxy type.
     * @param proxyClass The proxy class.
     * @return The proxy.
     * @throws NullPointerException If the plugin has no proxy package configured.
     */
    fun <T : Any> getProxy(proxyClass: Class<T>): T = Preconditions.checkNotNull(proxyFactory, "Plugin does not support proxies!").getProxy(proxyClass)

    /**
     * Get unwrapped config.
     * Does not use eco config system, don't use.
     *
     * @return The bukkit config.
     */
    @Deprecated("Use configYml instead.")
    final override fun getConfig(): FileConfiguration {
        this.logger.warning("Call to default config method in eco plugin!")

        return Objects.requireNonNull(this.configYml.toBukkit())
    }

    /**
     * Does not use eco config system, don't use.
     */
    @Deprecated("Use eco config system.")
    final override fun saveConfig() {
        this.logger.warning("Call to default config method in eco plugin!")

        super.saveConfig()
    }

    /**
     * Does not use eco config system, don't use.
     */
    @Deprecated("Use eco config system.")
    final override fun saveDefaultConfig() {
        this.logger.warning("Call to default config method in eco plugin!")

        super.saveDefaultConfig()
    }

    /**
     * Does not use eco config system, don't use.
     */
    @Deprecated("Use eco config system.")
    final override fun reloadConfig() {
        this.logger.warning("Call to default config method in eco plugin!")

        super.reloadConfig()
    }

    /**
     * Get custom bStats charts to submit alongside standard metrics.
     * Override to add plugin-specific charts.
     *
     * @return The charts.
     */
    open fun getCustomCharts(): List<EcoMetricsChart> = emptyList()

    /**
     * The package where proxies are contained.
     */
    open val proxyPackage: String
        get() = this.props.proxyPackage

    /**
     * Get the config handler.
     *
     * @return The config handler.
     */
    override fun getConfigHandler(): ConfigHandler = this.configHandler

    /**
     * Get the plugin's display module.
     *
     * The backing field is no longer populated, so this always returns null.
     *
     * @return Always null.
     */
    @Deprecated("Use displayModules instead.")
    open fun getDisplayModule(): DisplayModule? = this.legacyDisplayModule

    /**
     * The plugin's display modules, as an immutable copy.
     */
    open val displayModules: List<DisplayModule>
        get() = ImmutableList.copyOf(this.displayModuleList)

    /**
     * If the plugin is outdated.
     */
    open val isOutdated: Boolean
        get() = this.outdated

    /**
     * Create a NamespacedKey.
     *
     * @param key The key.
     * @return The namespaced key.
     */
    open fun createNamespacedKey(key: String): NamespacedKey = this.namespacedKeyFactory.create(key)

    /**
     * Create a metadata value.
     *
     * @param value The value.
     * @return The metadata value.
     */
    open fun createMetadataValue(value: Any): FixedMetadataValue = this.metadataValueFactory.create(value)

    /**
     * If all [PersistentDataKey]'s for this
     * plugin should be saved locally (via data.yml.) even if eco is using a database.
     */
    open val isUsingLocalStorage: Boolean
        get() = this.configYml.isUsingLocalStorage()

    /**
     * If players are given this plugin's crafting recipes in their recipe book when they join,
     * read from `discover-recipes` in config.yml.
     */
    open val discoversRecipes: Boolean
        get() = this.configYml.getBool("discover-recipes")

    final override fun getID(): String = Registry.tryFitPattern(this.name)

    override fun getFile(): File = super<PluginLifecycle>.getFile()

    private val loaderCategories: MutableList<NativeConfigCategory> = Collections.synchronizedList(ArrayList())

    /**
     * The config categories added with [addCategory].
     */
    val categories: List<NativeConfigCategory>
        get() = loaderCategories.toList()

    /**
     * Implementation notes:
     * - `registerChains(this.dataFolder.resolve("chains.yml").readConfig())`: Legacy chains.yml.
     */
    init {
        onLoad(LifecyclePosition.END) {
            for (category in loadConfigCategories()) {
                addCategory(category)
            }

            for (category in loaderCategories.filter { it.shouldPreload }) {
                category.reload(this, preload = true)
            }
        }

        onEnable(LifecyclePosition.START) {
            if (loaderCategories.isNotEmpty()) {
                Plugins.register(LoadedLibreforgePluginImpl(this))
            }
        }

        onReload(LifecyclePosition.START) {
            if (loaderCategories.isNotEmpty()) {
                registerChains(this.dataFolder.resolve("chains.yml").readConfig())
            }

            for (category in loaderCategories) {
                category.reload(this)
            }
        }
    }

    /**
     * Register every chain in the `chains` section of [chains], so effects can run them by ID.
     */
    fun registerChains(chains: Config) {
        for (config in chains.getSubsections("chains")) {
            Effects.register(
                config.getString("id"),
                Effects.compileChain(
                    config.getSubsections("effects"),
                    ViolationContext(this, "chains.yml")
                ) ?: continue
            )
        }
    }

    /**
     * Load default config categories.
     */
    open fun loadConfigCategories(): List<NativeConfigCategory> = emptyList()

    /**
     * If this plugin is disabled in [world], set by disabled-in-worlds in config.yml.
     */
    fun isDisabledIn(world: World): Boolean =
        configYml.getStrings("disabled-in-worlds").containsIgnoreCase(world.name)

    /**
     * If this plugin is disabled in the world [dispatcher] is in.
     */
    fun isDisabledFor(dispatcher: Dispatcher<*>): Boolean =
        dispatcher.location?.world?.let { isDisabledIn(it) } == true

    /**
     * Add a new [category].
     */
    fun addCategory(category: NativeConfigCategory) {
        category.copyConfigs(this)
        loaderCategories += category
    }

    /**
     * Static members of [EcoPlugin].
     */
    companion object {
        /**
         * Get an EcoPlugin by name.
         *
         * @param pluginName The name.
         * @return The plugin, or null if no eco plugin with that name is loaded.
         */
        @JvmStatic
        fun getPlugin(pluginName: String): EcoPlugin? = Eco.get().getPluginByName(pluginName)

        /**
         * Get all EcoPlugin names.
         *
         * @return The set of names.
         */
        @JvmStatic
        fun getPluginNames(): Set<String> = HashSet(Eco.get().getLoadedPlugins())
    }
}
