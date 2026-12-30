package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Offsets the location by the given amounts along each axis.
 *
 * Registered as the `translate_location` mutator. Reads `add_x`, `add_y` and `add_z`.
 */
object MutatorTranslateLocation : Mutator<NoCompileData>("translate_location") {
    override val description = "Offsets the location by the given amounts along each axis."

    override val categories = setOf("location")

    override val arguments = arguments {
        require(
            name = "add_x",
            message = "You must specify the value to add to x!",
            description = "The amount to add to the X coordinate.",
            type = ArgType.EXPRESSION,
            example = "0.5"
        )
        require(
            name = "add_y",
            message = "You must specify the value to add to y!",
            description = "The amount to add to the Y coordinate.",
            type = ArgType.EXPRESSION,
            example = "1.0"
        )
        require(
            name = "add_z",
            message = "You must specify the value to add to z!",
            description = "The amount to add to the Z coordinate.",
            type = ArgType.EXPRESSION,
            example = "-0.5"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location ?: return data

        return data.copy(
            location = location.clone().add(
                config.getDoubleFromExpression("add_x", data),
                config.getDoubleFromExpression("add_y", data),
                config.getDoubleFromExpression("add_z", data)
            )
        )
    }
}
