package wiki.ecohub.rules.effect

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.math.randDouble
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

private const val PERCENT = 100

/**
 * A permanent effect that stacks a percentage `chance` per dispatcher, for subclasses to roll with
 * [passesChance].
 *
 * @param id The effect ID.
 */
open class ChanceMultiplierEffect protected constructor(id: String) : Effect<NoCompileData>(id) {
    override val arguments = arguments {
        require(
            name = "chance",
            message = "You must specify the chance!",
            description = "The percentage chance (0–100) for this effect to activate. Supports expressions.",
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
            config.getDoubleFromExpression("chance", dispatcher.get<Player>())
        })
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        modifiers[dispatcher.uuid]?.removeIf { it.uuid == identifiers.uuid }
    }

    /**
     * Roll the combined chance of every active instance for a dispatcher.
     *
     * Each instance is an independent roll, so the result passes if any of them would.
     *
     * @param dispatcher The dispatcher.
     * @return If the roll passed.
     */
    protected fun passesChance(dispatcher: Dispatcher<*>): Boolean {
        var chance = 1.0

        for (modifier in modifiers[dispatcher.uuid].orEmpty()) {
            chance *= (PERCENT - modifier.modifier) / PERCENT
        }

        return randDouble(min = 0.0, max = 1.0) > chance
    }
}
