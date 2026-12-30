package wiki.ecohub.core.extension

import java.io.File
import java.net.URL
import java.net.URLClassLoader
import java.util.Collections
import java.util.Enumeration

/**
 * Loads an extension's jar. Classes come from the owning plugin first, then the jar,
 * then the extensions it depends on.
 *
 * Resources come from the jar first, otherwise an extension's `config.yml` would
 * resolve to the one inside the owning plugin. [getResources] lists the jar's first too.
 */
internal open class ExtensionClassLoader(
    jar: File,
    parent: ClassLoader?,
    private val dependencies: List<ExtensionClassLoader>
) : URLClassLoader(arrayOf(jar.toURI().toURL()), parent) {
    /**
     * Load a class from the jar only, never asking the parent or the dependencies, so other
     * plugins can look up an extension's classes without looping back through the owning plugin.
     */
    fun loadOwnClass(name: String, resolve: Boolean): Class<*> {
        val loaded = synchronized(getClassLoadingLock(name)) { findLoadedClass(name) ?: super.findClass(name) }
        if (resolve) {
            resolveClass(loaded)
        }
        return loaded
    }

    override fun findClass(name: String): Class<*> {
        try {
            return super.findClass(name)
        } catch (notInJar: ClassNotFoundException) {
            for (dependency in dependencies) {
                try {
                    return dependency.loadClass(name)
                } catch (_: ClassNotFoundException) {
                    continue
                }
            }

            throw notInJar
        }
    }

    override fun getResource(name: String): URL? =
        findResource(name) ?: super.getResource(name)

    // Compared by text, as URL.equals can resolve hosts.
    override fun getResources(name: String): Enumeration<URL> {
        val resources = findResources(name).toList() + super.getResources(name).toList()
        return Collections.enumeration(resources.distinctBy { it.toString() })
    }
}
