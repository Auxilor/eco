package wiki.ecohub.core.plugin.startup

import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform

/**
 * Makes plugins on Spigot take eco's classes and libraries before those of other plugins.
 *
 * Spigot looks a class up in the plugins a plugin depends on, in load order, which includes the
 * plugins eco soft-depends on. One of those with its own Adventure library that loads before eco
 * would give eco's dependents a different `Component` from the one eco uses.
 */
internal object SpigotClassLookup {
    private const val PLUGIN_CLASS_LOADER = "org.bukkit.plugin.java.PluginClassLoader"

    /**
     * Move eco to the front of the lookup.
     *
     * Does nothing on Paper, or while eco itself is still being created, as it is not in the lookup yet.
     */
    fun preferEco() {
        val ecoLoader = Eco::class.java.classLoader

        if (Platform.current.isPaper || ecoLoader.javaClass.name != PLUGIN_CLASS_LOADER) {
            return
        }

        runCatching { moveToFront(loadersOf(ecoLoader), ecoLoader) }.onFailure { exception ->
            Eco.get().getEcoPlugin().logger.warning("Could not put eco first in the class lookup: $exception")
        }
    }

    /**
     * Move [element] to the front of [list], if it is in it.
     *
     * It is added before the old entry is removed, so a lookup on another thread always finds it.
     */
    fun moveToFront(list: MutableList<Any>, element: Any) {
        val index = list.indexOf(element)

        if (index > 0) {
            list.add(0, element)
            list.removeAt(index + 1)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun loadersOf(ecoLoader: ClassLoader): MutableList<Any> {
        val pluginLoader = readField(owner = ecoLoader, name = "loader")
        return readField(owner = pluginLoader, name = "loaders") as MutableList<Any>
    }

    private fun readField(owner: Any, name: String): Any =
        owner.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(owner)
}
