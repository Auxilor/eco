package wiki.ecohub.core.extension

import io.papermc.paper.plugin.configuration.PluginMeta
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader
import io.papermc.paper.plugin.provider.classloader.PaperClassLoaderStorage
import io.papermc.paper.plugin.provider.classloader.PluginClassLoaderGroup
import org.bukkit.plugin.java.JavaPlugin
import java.io.File

/**
 * Registers extension class loaders in Paper's global class loader group, where every Bukkit plugin
 * looks up classes it does not have itself. Paper plugins only look in their dependencies, so the
 * classes are also shared through the owning plugin's library loader.
 */
internal object PaperExtensionClassLoaders : ExtensionClassLoaders {
    override fun create(jar: File, dependencies: List<ExtensionClassLoader>, owner: JavaPlugin): ExtensionClassLoader =
        PaperExtensionClassLoader(jar, dependencies, owner).also { register(it, jar, owner) }

    private fun register(classLoader: PaperExtensionClassLoader, jar: File, owner: JavaPlugin) {
        PaperClassLoaderStorage.instance().registerUnsafePlugin(classLoader)
        SpigotExtensionClassLoaders.share(classLoader, jar, owner)
    }

    override fun unregister(classLoader: ExtensionClassLoader) {
        SpigotExtensionClassLoaders.unshare(classLoader)
        if (classLoader is ConfiguredPluginClassLoader) {
            PaperClassLoaderStorage.instance().unregisterClassloader(classLoader)
        }
    }
}

private class PaperExtensionClassLoader(
    jar: File,
    dependencies: List<ExtensionClassLoader>,
    private val owner: JavaPlugin
) : ExtensionClassLoader(jar, owner.javaClass.classLoader, dependencies), ConfiguredPluginClassLoader {
    override fun getConfiguration(): PluginMeta = owner.pluginMeta

    override fun loadClass(name: String, resolve: Boolean, checkGlobal: Boolean, checkLibraries: Boolean): Class<*> =
        loadOwnClass(name, resolve)

    override fun init(plugin: JavaPlugin) = Unit

    override fun getPlugin(): JavaPlugin = owner

    override fun getGroup(): PluginClassLoaderGroup? = null
}
