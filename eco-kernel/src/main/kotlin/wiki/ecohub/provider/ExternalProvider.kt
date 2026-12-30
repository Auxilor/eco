package wiki.ecohub.provider

import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.core.registry.Registry

/**
 * An integration with a third-party plugin.
 *
 * Providers are created by an [ExternalProviderLoader], which holds the name of the plugin
 * they hook into, and register themselves into their service in [onLoad].
 *
 * Tasks go in [getTasks] and [getRepeatableTasks] rather than being scheduled in [onLoad]:
 * a reload cancels every task of the plugin, and only those two are scheduled again.
 */
interface ExternalProvider : Registrable {
    /**
     * The ID of this provider in its service's registry. Defaults to the class name.
     */
    override fun getID(): String = Registry.tryFitPattern(this.javaClass.simpleName)

    /**
     * Get the listeners to register when this provider loads.
     *
     * @return The listeners.
     */
    fun getListeners(): Collection<Listener> = emptyList()

    /**
     * Get the tasks to run once each time the loading plugin creates its tasks: when the
     * provider loads, and after every reload that cancels tasks.
     *
     * Called again each time, so the tasks can depend on config.
     *
     * @return The tasks.
     */
    fun getTasks(): Collection<ProviderTask> = emptyList()

    /**
     * Get the tasks to run repeatedly while this provider is loaded.
     *
     * Scheduled when the provider loads, and again after every reload that cancels tasks, so
     * a reload never leaves them stopped. Called again each time, so intervals can come from
     * config. Return nothing to run no task, for example when a feature is turned off.
     *
     * @return The tasks.
     */
    fun getRepeatableTasks(): Collection<RepeatableProviderTask> = emptyList()

    /**
     * Called when this provider loads, after [getListeners] are registered.
     *
     * @param plugin The plugin loading this provider.
     */
    fun onLoad(plugin: BaseEcoPlugin) {
    }

    /**
     * Called when the plugin that loaded this provider disables.
     *
     * @param plugin The plugin that loaded this provider.
     */
    fun onUnload(plugin: BaseEcoPlugin) {
    }
}
