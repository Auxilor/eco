package wiki.ecohub.modules.effectssystem.internal.mutator.location

import org.bukkit.Location
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Offsets the location by a distance in a direction rotated from the current facing direction.
 *
 * Registered as the `spin_location` mutator. Reads `angle` and `distance`.
 */
object MutatorSpinLocation : Mutator<NoCompileData>("spin_location") {
    override val description = "Offsets the location by a distance in a direction rotated from the current facing direction."

    override val categories = setOf("location")

    override val arguments = arguments {
        require(
            name = "angle",
            message = "You must specify the angle to rotate by!",
            description = "The angle in degrees to rotate around the Y axis.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
        require(
            name = "distance",
            message = "You must specify the distance from the current location!",
            description = "The distance from the current location to offset in the rotated direction.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location?.clone() ?: return data
        val world = location.world ?: return data
        val vector = location.toVector()

        val distanceVector = location.direction
            .rotateAroundY(Math.toRadians(config.getDoubleFromExpression("angle", data)))
        distanceVector.y = 0.0
        distanceVector
            .normalize()
            .multiply(config.getDoubleFromExpression("distance", data))

        vector.add(distanceVector)

        return data.copy(
            location = vector.let { Location(world, it.x, it.y, it.z) }
        )
    }
}
