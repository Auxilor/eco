package wiki.ecohub.rules.effect

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A permanent effect that stacks a `multiplier` per dispatcher, either for the elements listed
 * under [key] or, if it is absent, for every element.
 *
 * @param T The element type, such as a stat or skill.
 * @param id The effect ID.
 */
abstract class MultiMultiplierEffect<T : Any>(id: String) : Effect<NoCompileData>(id) {
    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    private val globalModifiers = ConcurrentHashMap<UUID, MutableList<IdentifiedModifier>>()
    private val modifiers = ConcurrentHashMap<UUID, ConcurrentHashMap<T, MutableList<IdentifiedModifier>>>()

    /**
     * The key to look for in arguments, e.g. "stat" or "skill".
     */
    abstract val key: String

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        if (config.has(key)) {
            val elements = config.getStrings(key).mapNotNull { getElement(it) }

            for (element in elements) {
                modifiers.getOrPut(dispatcher.uuid) { ConcurrentHashMap() }
                    .getOrPut(element) { CopyOnWriteArrayList() }
                    .add(IdentifiedModifier(identifiers.uuid) {
                    config.getDoubleFromExpression("multiplier", dispatcher.get())
                })
            }
        } else {
            globalModifiers.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(IdentifiedModifier(identifiers.uuid) {
                config.getDoubleFromExpression("multiplier", dispatcher.get())
            })
        }
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val uuid = dispatcher.uuid

        val dispatcherGlobalModifiers = globalModifiers[uuid]
        if (dispatcherGlobalModifiers != null) {
            dispatcherGlobalModifiers.removeIf { it.uuid == identifiers.uuid }

            if (dispatcherGlobalModifiers.isEmpty()) {
                globalModifiers.remove(uuid)
            }
        }

        val dispatcherModifiers = modifiers[uuid]
        if (dispatcherModifiers != null) {
            for (elementModifiers in dispatcherModifiers.values) {
                elementModifiers.removeIf { it.uuid == identifiers.uuid }
            }

            dispatcherModifiers.values.removeIf { it.isEmpty() }

            if (dispatcherModifiers.isEmpty()) {
                modifiers.remove(uuid)
            }
        }
    }

    /**
     * Get the combined multiplier for a dispatcher and element.
     *
     * @param dispatcher The dispatcher.
     * @param element The element.
     * @return The product of the global and element multipliers, or 1 if none are active.
     */
    protected fun getMultiplier(dispatcher: Dispatcher<*>, element: T): Double {
        val uuid = dispatcher.uuid
        var multiplier = 1.0

        for (modifier in globalModifiers[uuid].orEmpty()) {
            multiplier *= modifier.modifier
        }

        for (modifier in modifiers[uuid]?.get(element).orEmpty()) {
            multiplier *= modifier.modifier
        }

        return multiplier
    }

    /**
     * Get an element by [key], for example a stat.
     */
    abstract fun getElement(key: String): T?

    /**
     * Get all elements.
     */
    abstract fun getAllElements(): Collection<T>
}
