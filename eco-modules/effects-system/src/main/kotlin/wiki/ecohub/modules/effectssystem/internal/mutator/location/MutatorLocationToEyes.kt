package wiki.ecohub.modules.effectssystem.internal.mutator.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to the eye position of the player or the victim.
 *
 * Registered as the `location_to_eyes` mutator. Reads `entity`.
 */
object MutatorLocationToEyes : Mutator<NoCompileData>("location_to_eyes") {
    override val description = "Sets the location to the eye position of the player or the victim."

    override val categories = setOf("location", "player", "victim")

    override val arguments = arguments {
        require(name = "entity", message = "You must specify an entity! (player or victim)", getter = Config::getString) {
            it in listOf("player", "victim")
        }
        describe(
            "entity",
            description = "The entity to take the eye location from.",
            type = ArgType.STRING,
            choices = listOf("player", "victim")
        )
    }

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.LOCATION
        TriggerParameter.VICTIM becomes TriggerParameter.LOCATION
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val entity = if (config.getString("entity").equals("player", true)) {
            data.player
        } else {
            data.victim
        }

        return data.copy(
            location = entity?.eyeLocation
        )
    }
}
