package wiki.ecohub.modules.effectssystem.internal.condition.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the entity's Y coordinate is at or above the specified value.
 *
 * Registered as the `above_y` condition. Reads `y`.
 */
object ConditionAboveY : Condition<NoCompileData>("above_y") {
    override val description = "Passes when the entity's Y coordinate is at or above the specified value."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "y",
            message = "You must specify the y level!",
            description = "The minimum Y coordinate.",
            type = ArgType.EXPRESSION
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false

        return location.y >= config.getDoubleFromExpression("y", dispatcher.get())
    }
}
