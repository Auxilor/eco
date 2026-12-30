package wiki.ecohub.core.extension

import org.bukkit.command.CommandSender
import wiki.ecohub.config.file.ConfigHandler
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.PluginLike
import wiki.ecohub.provider.ExternalProvider
import wiki.ecohub.provider.ExternalProviderManager
import java.io.File
import java.util.logging.Logger

/**
 * An add-on for an [EcoPlugin], loaded from a jar in `plugins/<Plugin>/extensions/`.
 *
 * The jar needs an `extension.yml` (see [ExtensionManifest]), and the class named by `main`
 * needs a public constructor taking an [ExtensionContext]:
 *
 * ```kotlin
 * class MyExtension(context: ExtensionContext) : Extension(context) {
 *     override fun handleEnable() {
 *         plugin.eventManager.registerListener(MyListener())
 *     }
 * }
 * ```
 *
 * Each hook runs straight after the matching stage of the owning plugin, except
 * [handleDisable], which runs before the plugin starts to shut down. Listeners and tasks
 * registered through [plugin] are cleaned up by the plugin as usual.
 *
 * If a hook throws, the extension is stopped, along with every extension depending on it:
 * [handleDisable] runs straight away and no further hooks are called. Listeners and tasks
 * it registered through [plugin] stay until the plugin cancels them, so [handleDisable]
 * should release anything that must not outlive the extension.
 *
 * An extension is an [ExternalProvider], and can implement any provider
 * interface. When it enables, it is loaded through the plugin's
 * [ExternalProviderManager] before [handleEnable]: its
 * [getListeners] are registered, [onLoad] runs, and its [getTasks] and
 * [getRepeatableTasks] are scheduled, again after every reload. When it stops or the plugin
 * disables, [onUnload] runs after [handleDisable], and its listeners and tasks are removed.
 *
 * Extensions are configs' owners too: a config created with an extension is stored in its
 * data folder, is seeded from its jar, and updates when the plugin reloads.
 *
 * @param context The context, given by the [ExtensionManager].
 */
open class Extension(context: ExtensionContext) : PluginLike {
    /**
     * The plugin that owns this extension.
     */
    val plugin: EcoPlugin = context.plugin

    /**
     * The extension's manifest.
     */
    val manifest: ExtensionManifest = context.manifest

    private val jar: File = context.jar

    private val dataFolder: File = context.dataFolder

    private val logger: Logger = ExtensionLogger(plugin.logger, manifest.id)

    /**
     * Called after the plugin has loaded.
     */
    open fun handleLoad() {
    }

    /**
     * Called after the plugin has enabled.
     */
    open fun handleEnable() {
    }

    /**
     * Add subcommands to the plugin's main command, the one named after the plugin.
     *
     * Called once, after [handleEnable]. They are removed when the extension stops. A
     * subcommand needs the main command's permission unless it sets its own, and its sender
     * always needs the main command's too. A name the command already has is logged and left
     * out: the plugin's own come first, then those of extensions in the order they load.
     *
     * ```kotlin
     * override fun addSubcommands(command: CommandBuilder<CommandSender>) {
     *     command.subcommand(name = "example", permission = "myplugin.command.example") {
     *         executes { sender.sendMessage("Hello") }
     *     }
     * }
     * ```
     *
     * @param command The builder to add them to. Only its subcommands are used.
     */
    open fun addSubcommands(command: CommandBuilder<CommandSender>) {
    }

    /**
     * Called after the plugin's after load stage, once the server is up, and before the
     * full reload that follows it.
     */
    open fun handleAfterLoad() {
    }

    /**
     * Called after the plugin has reloaded.
     */
    open fun handleReload() {
    }

    /**
     * Called after the plugin has created its tasks, whenever tasks have been cancelled.
     */
    open fun createTasks() {
    }

    /**
     * Called before the plugin disables, or when the extension is stopped after a failure.
     */
    open fun handleDisable() {
    }

    /**
     * The extension's ID from its manifest, which is also its ID as a provider.
     */
    override fun getID(): String = manifest.id

    override fun getDataFolder(): File = dataFolder

    override fun getConfigHandler(): ConfigHandler = plugin.getConfigHandler()

    override fun getLogger(): Logger = logger

    override fun getFile(): File = jar
}
