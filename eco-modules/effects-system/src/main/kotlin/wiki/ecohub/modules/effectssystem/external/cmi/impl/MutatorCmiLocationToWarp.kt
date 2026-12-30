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
 * Sets the location to the location of a CMI warp.
 *
 * Registered as the `cmi_location_to_warp` mutator. Reads `warp`.
 */
object MutatorCmiLocationToWarp : Mutator<NoCompileData>("cmi_location_to_warp") {
    override val description = "Sets the location to the location of a CMI warp."
    override val categories = setOf("location")
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "No-ops if no warp with the given name exists."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.LOCATION)
    }

    override val arguments = arguments {
        require(
            name = "warp",
            message = "You must specify the warp name!",
            description = "The name of the CMI warp to read the location from.",
            type = ArgType.STRING
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val location = CMI.getInstance()?.warpManager
            ?.getWarp(config.getString("warp"))
            ?.loc
            ?.bukkitLoc
            ?: return data

        return data.copy(
            location = location
        )
    }
}
