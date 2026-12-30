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
 * Passes when the light level at the dispatcher's location is at or below the specified value.
 *
 * Registered as the `light_level_below` condition. Reads `level`.
 */
object ConditionLightLevelBelow : Condition<NoCompileData>("light_level_below") {
    override val description = "Passes when the light level at the dispatcher's location is at or below the specified value."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "level",
            message = "You must specify maximum light level!",
            description = "The maximum light level (0–15) allowed at the location.",
            type = ArgType.INT
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false

        val level = config.getIntFromExpression("level", dispatcher.get())

        return location.block.lightLevel <= level
    }
}
