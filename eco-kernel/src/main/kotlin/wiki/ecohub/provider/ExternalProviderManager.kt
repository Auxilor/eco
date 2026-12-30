package wiki.ecohub.provider

import org.bukkit.Server
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.plugin.Plugin
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.platform.registerListener
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.core.scheduler.Scheduler
import wiki.ecohub.util.attemptExternal
import java.util.Collections
import java.util.logging.Level

/**
 * Loads and unloads a plugin's [ExternalProvider]s.
 *
 * Every provider goes through [load], whether it comes from an [ExternalProviderLoader], is
 * created by the plugin directly, or is an [Extension]: its listeners
 * are registered, [ExternalProvider.onLoad] runs, and its tasks are scheduled, then scheduled
 * again by [createTasks] after every reload that cancels tasks.
 *
 * A provider from a loader is only created if the plugin the loader names is installed and
 * not disabled, so its third-party classes are never loaded otherwise.
 *
 * @param plugin The plugin that owns the providers.
 */
class ExternalProviderManager(
    private val plugin: BaseEcoPlugin
) {
    /**
     * What a loaded provider has set up, so that it can be undone on its own.
     *
     * @property integration The plugin it hooks into, or null if it was not loaded for one.
     */
    private class LoadedProvider(val integration: String?) {
        val listeners: MutableList<Listener> = Collections.synchronizedList(ArrayList())

        // Replaced on every createTasks, as the plugin has cancelled the old ones by then.
        var tasks: List<EcoTask> = emptyList()
    }

    /**
     * Every loaded provider, in load order.
     */
    private val loaded: MutableMap<ExternalProvider, LoadedProvider> = Collections.synchronizedMap(LinkedHashMap())

    /**
     * Create and load a provider for every installed, non-disabled plugin.
     */
    fun load() {
        load(plugin.getExternalProviderLoaders())
    }

    /**
     * Create and load a provider for every installed, non-disabled plugin among [loaders].
     *
     * @param loaders The loaders, such as those of an [Extension].
     */
    fun load(loaders: List<ExternalProviderLoader>) {
        val installed = usablePlugins(plugin.ecoServer).map(String::lowercase).toSet()
        for (loader in loaders) {
            if (loader.pluginName.lowercase() !in installed || plugin.isProviderDisabled(loader.pluginName)) {
                continue
            }
            load(loader)
        }
    }

    /**
     * Load a provider: register its listeners, run [ExternalProvider.onLoad], and schedule
     * its tasks.
     *
     * A provider that throws is logged and left unloaded, with anything it registered undone.
     *
     * @param provider    The provider.
     * @param integration The plugin it hooks into, if it was loaded for one. Only these are
     *                    listed by [getLoaded].
     * @return If the provider loaded.
     */
    @JvmOverloads
    fun load(provider: ExternalProvider, integration: String? = null): Boolean {
        if (provider in loaded) {
            return true
        }

        val state = LoadedProvider(integration)
        loaded[provider] = state

        return succeeds("load external provider ${integration ?: provider.getID()}") {
            provider.getListeners().forEach { listener ->
                registerListener(listener)
                state.listeners.add(listener)
            }
            provider.onLoad(plugin)
            (plugin as? EcoPlugin)?.run { schedule(provider, state, scheduler) }
        }.also { success ->
            if (!success) {
                undo(state)
                loaded.remove(provider)
            }
        }
    }

    /**
     * Schedule the tasks of every loaded provider, after the plugin has cancelled its tasks.
     *
     * @param scheduler The plugin's scheduler.
     */
    fun createTasks(scheduler: Scheduler) {
        for ((provider, state) in loaded) {
            schedule(provider, state, scheduler)
        }
    }

    /**
     * Unload a provider: run [ExternalProvider.onUnload], unregister its listeners, and cancel
     * its tasks.
     *
     * @param provider The provider.
     */
    fun unload(provider: ExternalProvider) {
        val state = loaded.remove(provider) ?: return
        succeeds("unload external provider ${state.integration ?: provider.getID()}") {
            provider.onUnload(plugin)
        }
        undo(state)
    }

    /**
     * Unload every provider, last loaded first.
     */
    fun unload() {
        loaded.keys.toList().asReversed().forEach(::unload)
    }

    /**
     * Unload the providers of every integration whose plugin is not enabled.
     *
     * Call once the server has started: a plugin that loads after the worlds may fail to enable after its
     * provider was loaded.
     */
    fun unloadDisabled() {
        val enabled = plugin.ecoServer.pluginManager.plugins
            .filter { it.isEnabled }
            .mapTo(HashSet()) { it.name.lowercase() }

        getLoaded().filterValues { it.lowercase() !in enabled }.keys.forEach(::unload)
    }

    /**
     * Get the providers loaded for an integration, mapped to the plugin each hooks into.
     *
     * Providers loaded without an integration, such as extensions, are not listed.
     *
     * @return The providers.
     */
    fun getLoaded(): Map<ExternalProvider, String> =
        loaded.entries.mapNotNull { (provider, state) -> state.integration?.let { provider to it } }.toMap()

    private fun load(loader: ExternalProviderLoader) {
        val provider = guard("load external provider for ${loader.pluginName}") {
            loader.create(plugin)
        } ?: return

        load(provider, loader.pluginName)
    }

    private fun schedule(
        provider: ExternalProvider,
        state: LoadedProvider,
        scheduler: Scheduler
    ) {
        state.tasks = provider.scheduleTasks(scheduler, plugin.logger)
    }

    private fun registerListener(listener: Listener) {
        val eventManager = (plugin as? EcoPlugin)?.eventManager
        if (eventManager != null) {
            eventManager.registerListener(listener)
        } else {
            plugin.ecoServer.registerListener(listener)
        }
    }

    private fun undo(state: LoadedProvider) {
        state.tasks.forEach { it.cancel() }
        state.tasks = emptyList()

        val eventManager = (plugin as? EcoPlugin)?.eventManager
        for (listener in state.listeners) {
            if (eventManager != null) {
                eventManager.unregisterListener(listener)
            } else {
                HandlerList.unregisterAll(listener)
            }
        }
        state.listeners.clear()
    }

    /**
     * Run provider code, logging and swallowing what a third-party plugin with a broken API
     * throws, so one provider can't stop the plugin enabling or disabling.
     */
    private inline fun <T> guard(action: String, block: () -> T): T? = attemptExternal {
        block()
    }.getOrElse { e ->
        plugin.logger.log(Level.WARNING, "Failed to $action", e)
        null
    }

    private inline fun succeeds(action: String, block: () -> Unit): Boolean =
        guard(action, block) != null

    /**
     * Get the names of every plugin on the server that is enabled, or that still can be.
     *
     * A soft dependency of the plugin enables first, so one that is not enabled by now failed to, unless the
     * two depend on each other or it only loads after the worlds and the plugin does not.
     */
    private fun usablePlugins(server: Server): Set<String> =
        server.pluginManager.plugins.filterNot(::hasFailed).mapTo(LinkedHashSet()) { it.name }

    private fun hasFailed(other: Plugin): Boolean {
        if (other.isEnabled || !plugin.isEnabled) {
            return false
        }

        val dependencies = plugin.description.run { depend + softDepend }
        val otherDependencies = other.description.run { depend + softDepend }

        val isLater = other.description.load > plugin.description.load

        return other.name in dependencies && plugin.name !in otherDependencies && !isLater
    }
}
