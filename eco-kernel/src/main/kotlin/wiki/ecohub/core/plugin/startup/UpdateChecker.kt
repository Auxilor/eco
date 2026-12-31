package wiki.ecohub.core.plugin.startup

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.function.Consumer

/**
 * Class to check for updates of a plugin on EcoHub.
 *
 * Create an update checker for a plugin, using its EcoHub ID.
 *
 * @param plugin The plugin to check.
 */
open class UpdateChecker(
    private val plugin: EcoPlugin
) {
    /**
     * Get the latest version of the plugin from EcoHub.
     *
     * The lookup runs asynchronously, and is shared by every plugin. The callback is invoked, off the
     * main thread, with the latest version string; it is never invoked if the plugin has no version on
     * EcoHub, or if the request fails, which logs one warning.
     *
     * @param callback The process to run after checking.
     */
    open fun getVersion(callback: Consumer<in String>) {
        this.getPlugin().scheduler.async().run {
            this.getPlugin().ecoHubId?.let { LatestVersions.shared[it] }?.let { callback.accept(it) }
        }
    }

    /**
     * Get the plugin.
     *
     * @return The plugin.
     */
    open fun getPlugin(): EcoPlugin = plugin
}
