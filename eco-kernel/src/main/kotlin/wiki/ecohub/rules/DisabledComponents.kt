package wiki.ecohub.rules

import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.core.registry.Registrable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The components left unregistered because the module they need, as set by [RequiresModule], is
 * not running.
 */
object DisabledComponents {
    private val modules = ConcurrentHashMap<String, String>()

    private class Gated(val id: String, val unregister: () -> Unit)

    private val registered = ConcurrentHashMap<String, MutableList<Gated>>()

    /**
     * Drop every component needing a module that is not running, recording each one in
     * [disabled] by module.
     *
     * @param T The type of the components.
     * @param components The components to check.
     * @param disabled   The IDs left out, by the module they need; filled by this call.
     * @return The components that can be registered.
     */
    fun <T : Any> filterEnabled(components: List<T>, disabled: MutableMap<String, MutableList<String>>): List<T> =
        components.filter { isEnabled(it, disabled) }

    private fun isEnabled(component: Any, disabled: MutableMap<String, MutableList<String>>): Boolean {
        val module = component.javaClass.getAnnotation(RequiresModule::class.java)?.id ?: return true
        val id = (component as? Registrable)?.getID() ?: component.javaClass.simpleName

        if (Eco.get().getEcoPlugin().modules[module] != null) {
            modules.remove(id)
            return true
        }

        modules[id] = module
        disabled.getOrPut(module) { mutableListOf() }.add(id)
        return false
    }

    /**
     * Register every component whose module is running, as [filterEnabled] decides, and remember the
     * ones needing a module so they can be taken back out if it stops.
     *
     * @param T The type of the components.
     * @param components The components to check.
     * @param disabled   The IDs left out, by the module they need; filled by this call.
     * @param register   Registers a component.
     * @param unregister Removes a registered component again.
     */
    fun <T : Any> registerEnabled(
        components: List<T>,
        disabled: MutableMap<String, MutableList<String>>,
        register: (T) -> Unit,
        unregister: (T) -> Unit
    ) {
        for (component in filterEnabled(components, disabled)) {
            register(component)

            val module = component.javaClass.getAnnotation(RequiresModule::class.java)?.id ?: continue
            val id = (component as? Registrable)?.getID() ?: component.javaClass.simpleName
            registered.getOrPut(module) { CopyOnWriteArrayList() }
                .add(Gated(id) { unregister(component) })
        }
    }

    /**
     * Take out every component registered through [registerEnabled] that needs [module], as it has
     * stopped, so configs compiled from now on are told it is disabled.
     *
     * @param module The ID of the module that stopped.
     */
    fun moduleStopped(module: String) {
        val gated = registered.remove(module) ?: return

        for (component in gated) {
            component.unregister()
            modules[component.id] = module
        }
    }

    /**
     * Log one line per module naming why it is not running and what was disabled because of it.
     *
     * @param plugin   The plugin whose logger reports it.
     * @param disabled The IDs left out, by module, from [filterEnabled].
     */
    fun logDisabled(plugin: BaseEcoPlugin, disabled: Map<String, List<String>>) {
        for ((module, ids) in disabled) {
            val reason = Eco.get().getEcoPlugin().modules.failureReason(module) ?: "not installed"
            plugin.logger.warning("Module $module did not load ($reason): disabled ${ids.joinToString(", ")}")
        }
    }

    /**
     * The config error for a component ID that was disabled.
     *
     * @param kind What the component is, such as "Effect".
     * @param id   The ID used in the config.
     * @return The message, or null if the ID was not disabled.
     */
    fun message(kind: String, id: String?): String? {
        val module = modules[id ?: return null] ?: return null
        return "$kind $id is disabled: module $module did not load"
    }
}
