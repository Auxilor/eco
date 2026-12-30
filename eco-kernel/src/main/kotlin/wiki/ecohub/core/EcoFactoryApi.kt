package wiki.ecohub.core

import org.bukkit.NamespacedKey
import wiki.ecohub.config.file.ConfigHandler
import wiki.ecohub.core.event.EventManager
import wiki.ecohub.core.nms.ProxyFactory
import wiki.ecohub.core.platform.MetadataValueFactory
import wiki.ecohub.core.platform.NamespacedKeyFactory
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.Scheduler
import java.util.logging.Logger

/**
 * Creates the parts every plugin is built from.
 */
interface EcoFactoryApi {
    /**
     * Create a scheduler.
     *
     * @param plugin The plugin.
     * @return The scheduler.
     */
    fun createScheduler(plugin: EcoPlugin): Scheduler

    /**
     * Create an event manager.
     *
     * @param plugin The plugin.
     * @return The event manager.
     */
    fun createEventManager(plugin: EcoPlugin): EventManager

    /**
     * Create a NamespacedKey factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    fun createNamespacedKeyFactory(plugin: EcoPlugin): NamespacedKeyFactory

    /**
     * Create a MetadataValue factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    fun createMetadataValueFactory(plugin: EcoPlugin): MetadataValueFactory

    /**
     * Create a config handler.
     *
     * @param plugin The plugin.
     * @return The handler.
     */
    fun createConfigHandler(plugin: EcoPlugin): ConfigHandler

    /**
     * Create a logger.
     *
     * @param plugin The plugin.
     * @return The logger.
     */
    fun createLogger(plugin: EcoPlugin): Logger

    /**
     * Get NOOP logger.
     *
     * @return The logger.
     */
    fun getNOOPLogger(): Logger

    /**
     * Create a PAPI integration.
     *
     * @param plugin The plugin.
     */
    fun createPAPIIntegration(plugin: EcoPlugin)

    /**
     * Create a proxy factory.
     *
     * @param plugin The plugin.
     * @return The factory.
     */
    fun createProxyFactory(plugin: EcoPlugin): ProxyFactory

    /**
     * Create a [NamespacedKey] quickly.
     *
     * Bypasses the constructor, allowing for the creation of invalid keys, therefore this is
     * considered unsafe and should only be called after the key has been confirmed to be valid.
     *
     * @param namespace The namespace.
     * @param key       The key.
     * @return The key.
     */
    fun createNamespacedKey(namespace: String, key: String): NamespacedKey
}
