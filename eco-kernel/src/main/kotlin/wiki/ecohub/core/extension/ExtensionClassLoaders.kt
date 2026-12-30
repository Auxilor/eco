package wiki.ecohub.core.extension

import org.bukkit.plugin.java.JavaPlugin
import wiki.ecohub.core.platform.Platform
import java.io.File

/**
 * Creates extension class loaders and makes their classes visible to other plugins, the way
 * the server platform allows.
 */
internal interface ExtensionClassLoaders {
    /**
     * Create the class loader of an extension jar and make its classes visible to other plugins.
     *
     * @param jar          The extension jar.
     * @param dependencies The class loaders of the extensions it depends on.
     * @param owner        The plugin owning the extension.
     * @return The class loader.
     */
    fun create(jar: File, dependencies: List<ExtensionClassLoader>, owner: JavaPlugin): ExtensionClassLoader

    /**
     * Hide the classes of a class loader from other plugins again, before it is closed.
     *
     * @param classLoader The class loader.
     */
    fun unregister(classLoader: ExtensionClassLoader)

    /**
     * Static members of [ExtensionClassLoaders].
     */
    companion object {
        /** Only the chosen implementation loads, so Spigot never resolves a Paper type. */
        val current: ExtensionClassLoaders =
            if (Platform.current.isPaper) PaperExtensionClassLoaders else SpigotExtensionClassLoaders
    }
}
