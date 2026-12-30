package wiki.ecohub.modules.effectssystem.internal.condition.location

import org.bukkit.util.Vector
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import kotlin.math.pow

/**
 * Passes when the entity is within the specified radius of a given coordinate.
 *
 * Registered as the `within_radius_of` condition. Reads `x`, `y`, `z` and `radius`.
 */
object ConditionWithinRadiusOf : Condition<NoCompileData>("within_radius_of") {
    override val description = "Passes when the entity is within the specified radius of a given coordinate."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "x",
            message = "You must specify the x coordinate!",
            description = "The X coordinate of the target location.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "y",
            message = "You must specify the y coordinate!",
            description = "The Y coordinate of the target location.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "z",
            message = "You must specify the z coordinate!",
            description = "The Z coordinate of the target location.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The maximum distance from the target location.",
            type = ArgType.EXPRESSION,
            example = "15 + %level% * 0.5"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false

        val vector = Vector(
            config.getDoubleFromExpression("x", dispatcher.get()),
            config.getDoubleFromExpression("y", dispatcher.get()),
            config.getDoubleFromExpression("z", dispatcher.get())
        )

        val dist = config.getDoubleFromExpression("radius", dispatcher.get()).pow(2)

        return location.toVector().distanceSquared(vector) <= dist
    }
}
