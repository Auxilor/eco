package wiki.ecohub.core.command

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.Registry

/**
 * The registry of commands from commands.yml.
 */
object CustomCommands : Registry<CustomCommand>() {
    /**
     * Load a command from config and register it.
     *
     * Reads `id`, `alias` and `permission`.
     *
     * @param config The command config.
     * @param plugin The plugin.
     */
    fun load(config: Config, plugin: EcoPlugin) {
        val id = config.getString("id")
        val alias = config.getString("alias")
        val permission = config.getStringOrNull("permission")

        register(CustomCommand(id, alias, permission, plugin, config))
    }

    /**
     * Unregister every command and clear the registry.
     */
    fun clearAndUnregister() {
        values().forEach { it.onRemove() }
        clear()
    }
}
