package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Rotates the location to face towards another point in the trigger.
 *
 * Registered as the `location_look_at` mutator. Reads `target`.
 */
object MutatorLocationLookAt : Mutator<NoCompileData>("location_look_at") {
    override val description = "Rotates the location to face towards another point in the trigger."

    override val categories = setOf("location")

    override val additionalInfo = listOf(
        "Only changes the direction of the location, not its position.",
        "No-ops if the target is missing or is at the exact same position as the location."
    )

    override val arguments = arguments {
        require(name = "target", message = "You must specify a target to look at!", getter = Config::getString) {
            it in listOf("player", "victim", "block", "projectile", "dispatcher")
        }
        describe(
            "target",
            description = "The point in the trigger data to face towards.",
            type = ArgType.STRING,
            choices = listOf("player", "victim", "block", "projectile", "dispatcher")
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = data.location?.clone() ?: return data

        val target = when (config.getString("target").lowercase()) {
            "player" -> data.player?.location
            "victim" -> data.victim?.location
            "block" -> data.block?.run { location.add(0.5, 0.5, 0.5) }
            "projectile" -> data.projectile?.location
            else -> data.dispatcher.location
        } ?: return data

        val direction = target.toVector().subtract(location.toVector())

        if (direction.lengthSquared() == 0.0) {
            return data
        }

        location.direction = direction

        return data.copy(location = location)
    }
}
