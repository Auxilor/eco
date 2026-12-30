package wiki.ecohub.core.extension

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.lang.reflect.Field
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Level

/**
 * Spigot has no API to share classes between plugins. A plugin that depends on the owning
 * plugin looks up classes in the owner's library loader, so that loader is wrapped in one that
 * also checks the extension jars.
 */
internal object SpigotExtensionClassLoaders : ExtensionClassLoaders {
    override fun create(jar: File, dependencies: List<ExtensionClassLoader>, owner: JavaPlugin): ExtensionClassLoader {
        val classLoader = ExtensionClassLoader(jar, owner.javaClass.classLoader, dependencies)
        share(classLoader, jar, owner)

        return classLoader
    }

    override fun unregister(classLoader: ExtensionClassLoader) = unshare(classLoader)

    /**
     * Make an extension's classes visible to the plugins that depend on the owning plugin, through the
     * owner's library loader. Paper plugins also look up their dependencies' classes there.
     *
     * @param classLoader The extension class loader.
     * @param jar         The extension jar.
     * @param owner       The plugin owning the extension.
     */
    fun share(classLoader: ExtensionClassLoader, jar: File, owner: JavaPlugin) {
        runCatching { libraryLoaderOf(owner.javaClass.classLoader).extensions += classLoader }.onFailure {
            owner.logger.log(Level.WARNING, "Could not share the classes of ${jar.name} with other plugins", it)
        }
    }

    /**
     * Hide an extension's classes from the owner's library loader again.
     *
     * @param classLoader The extension class loader.
     */
    fun unshare(classLoader: ExtensionClassLoader) {
        runCatching {
            (libraryLoaderField(classLoader.parent).get(classLoader.parent) as? ExtensionLibraryLoader)
                ?.run { extensions.remove(classLoader) }
        }
    }

    private fun libraryLoaderOf(pluginClassLoader: ClassLoader): ExtensionLibraryLoader {
        val field = libraryLoaderField(pluginClassLoader)

        val libraries = field.get(pluginClassLoader)

        return libraries as? ExtensionLibraryLoader
            ?: ExtensionLibraryLoader(libraries as? ClassLoader).also { field.set(pluginClassLoader, it) }
    }

    private fun libraryLoaderField(pluginClassLoader: ClassLoader): Field =
        pluginClassLoader.javaClass.getDeclaredField("libraryLoader").apply { isAccessible = true }
}

/**
 * Finds classes in a plugin's libraries, then in its extension jars. It defines no classes
 * itself, so it takes no class loading lock.
 */
private class ExtensionLibraryLoader(private val libraries: ClassLoader?) : ClassLoader(null) {
    val extensions = CopyOnWriteArrayList<ExtensionClassLoader>()

    override fun loadClass(name: String, resolve: Boolean): Class<*> {
        if (libraries != null) {
            try {
                return libraries.loadClass(name)
            } catch (_: ClassNotFoundException) {
            }
        }

        for (extension in extensions) {
            try {
                return extension.loadOwnClass(name, resolve)
            } catch (_: ClassNotFoundException) {
                continue
            }
        }

        throw ClassNotFoundException(name)
    }
}
