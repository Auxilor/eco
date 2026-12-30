package wiki.ecohub.rules.effect

import org.bukkit.entity.Player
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
 * A permanent effect that stacks a `multiplier` per dispatcher, for subclasses to read with
 * [getMultiplier].
 *
 * @param id The effect ID.
 */
open class MultiplierEffect protected constructor(id: String) : Effect<NoCompileData>(id) {
    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    private val modifiers = ConcurrentHashMap<UUID, MutableList<IdentifiedModifier>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        modifiers.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(IdentifiedModifier(identifiers.uuid) {
            config.getDoubleFromExpression("multiplier", dispatcher.get<Player>())
        })
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val uuid = dispatcher.uuid

        val dispatcherModifiers = modifiers[uuid] ?: return
        dispatcherModifiers.removeIf { it.uuid == identifiers.uuid }

        if (dispatcherModifiers.isEmpty()) {
            modifiers.remove(uuid)
        }
    }

    /**
     * Get the combined multiplier for a dispatcher.
     *
     * @param dispatcher The dispatcher.
     * @return The product of every active multiplier, or 1 if none are active.
     */
    protected fun getMultiplier(dispatcher: Dispatcher<*>): Double {
        val uuid = dispatcher.uuid
        var multiplier = 1.0

        for (modifier in modifiers[uuid].orEmpty()) {
            multiplier *= modifier.modifier
        }

        return multiplier
    }

}
