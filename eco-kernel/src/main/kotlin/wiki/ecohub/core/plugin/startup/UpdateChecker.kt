package wiki.ecohub.core.plugin.startup

import wiki.ecohub.core.plugin.EcoPlugin
import java.io.IOException
import java.net.URI
import java.net.URISyntaxException
import java.util.Scanner
import java.util.function.Consumer

/**
 * Class to check for updates of a plugin on polymart.
 *
 * Create an update checker for a plugin, using its polymart resource ID.
 *
 * @param plugin The plugin to check.
 */
open class UpdateChecker(
    private val plugin: EcoPlugin
) {
    /**
     * Get the latest version of the plugin from polymart.
     *
     * The lookup runs asynchronously. The callback is invoked, off the main thread, with the latest
     * version string; if the request fails, a warning is logged and the callback is never invoked.
     *
     * @param callback The process to run after checking.
     */
    open fun getVersion(callback: Consumer<in String>) {
        this.getPlugin().scheduler.async().run {
            try {
                fetchVersion()?.let { callback.accept(it) }
            } catch (e: IOException) {
                this.getPlugin().getLogger().warning("Failed to check for updates: " + e.message)
            } catch (e: URISyntaxException) {
                this.getPlugin().getLogger().warning("Failed to check for updates: " + e.message)
            }
        }
    }

    private fun fetchVersion(): String? {
        val url = URI(
            "https://api.polymart.org/v1/getResourceInfoSimple?key=version&resource_id=" + this.getPlugin().resourceId
        ).toURL()

        return Scanner(url.openStream()).use { scanner -> if (scanner.hasNext()) scanner.next() else null }
    }

    /**
     * Get the plugin.
     *
     * @return The plugin.
     */
    open fun getPlugin(): EcoPlugin = plugin
}
