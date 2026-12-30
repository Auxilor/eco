package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the location to the location of one of the player's CMI homes.
 *
 * Registered as the `cmi_location_to_home` mutator. Reads `home`.
 */
object MutatorCmiLocationToHome : Mutator<NoCompileData>("cmi_location_to_home") {
    override val description = "Sets the location to the location of one of the player's CMI homes."
    override val categories = setOf("location", "player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "No-ops if there is no player, or if the player has no home with the given name."
    )

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.LOCATION
    }

    override val arguments = arguments {
        require(
            name = "home",
            message = "You must specify the home name!",
            description = "The name of the player's CMI home to read the location from.",
            type = ArgType.STRING
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val player = data.player ?: return data
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return data
        val location = user.getHome(config.getString("home"))?.loc?.bukkitLoc ?: return data

        return data.copy(
            location = location
        )
    }
}
