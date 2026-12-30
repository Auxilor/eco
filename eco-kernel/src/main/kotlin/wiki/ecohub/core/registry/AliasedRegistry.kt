package wiki.ecohub.core.registry

import java.util.concurrent.ConcurrentHashMap

/**
 * A registrable that can also be found by alias IDs.
 */
interface Aliased : KRegistrable {
    /**
     * Alternative IDs that resolve to this element, such as IDs it was previously known by.
     */
    val aliases: Set<String>
}

/**
 * A registry that also resolves elements by their [Aliased.aliases].
 *
 * When an ID and an alias clash, the most recently registered element wins.
 */
open class AliasedRegistry<T : Aliased> protected constructor() : Registry<T>() {
    private val aliasRegistry = ConcurrentHashMap<String, T>()

    override fun get(id: String): T? = aliasRegistry[id] ?: super[id]

    override fun onRegister(element: T) {
        aliasRegistry.remove(element.id)

        for (alias in element.aliases) {
            aliasRegistry[alias] = element
        }
    }

    override fun onRemove(element: T) {
        aliasRegistry.values.removeIf { it == element }
    }
}
