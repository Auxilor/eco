package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.getTrack
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the value to the position of the primary group of the player in a LuckPerms track.
 *
 * Registered as the `lp_value_to_track_position` mutator. Reads `track`.
 */
object MutatorLpValueToTrackPosition : Mutator<NoCompileData>("lp_value_to_track_position") {
    override val description = "Sets the value to the position of the primary group of the player in a LuckPerms track."

    override val categories = setOf("value", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Positions start at 0, which is the first group in the track.",
        "No-ops if the track is not loaded or if the primary group is not in the track."
    )

    override val arguments = arguments {
        require(
            name = "track",
            message = "You must specify the track!",
            description = "The name of the LuckPerms track.",
            type = ArgType.STRING,
            example = "ranks"
        )
    }

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VALUE)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val user = data.player?.lpUser ?: return data
        val track = getTrack(config.getString("track")) ?: return data

        val position = track.groups.indexOfFirst { it.equals(user.primaryGroup, ignoreCase = true) }

        if (position < 0) {
            return data
        }

        return data.copy(
            value = position.toDouble()
        )
    }
}
