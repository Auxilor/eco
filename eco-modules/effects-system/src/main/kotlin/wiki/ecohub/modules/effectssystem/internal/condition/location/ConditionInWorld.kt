package wiki.ecohub.modules.effectssystem.internal.condition.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

/**
 * Passes when the dispatcher is located in the specified world.
 *
 * Registered as the `in_world` condition. Reads `world`.
 */
object ConditionInWorld : Condition<NoCompileData>("in_world") {
    override val description = "Passes when the dispatcher is located in the specified world."

    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "world",
            message = "You must specify the world name!",
            description = "The name of the world to check against.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false

        return location.world.name.equals(config.getString("world"), ignoreCase = true)
    }
}
