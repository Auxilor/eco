package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.modules.effectssystem.external.luckperms.getTrack
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the group below the primary group of the player in a LuckPerms track.
 *
 * Registered as the `lp_text_to_track_previous_group` mutator. Reads `track`.
 */
object MutatorLpTextToTrackPreviousGroup : Mutator<NoCompileData>("lp_text_to_track_previous_group") {
    override val description = "Sets the text to the group below the primary group of the player in a LuckPerms track."

    override val categories = setOf("chat", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "No-ops if the track is not loaded, or if the player is already in the first group of the track."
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
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val user = data.player?.lpUser ?: return data
        val track = getTrack(config.getString("track")) ?: return data
        val group = LuckPermsManager.luckPerms?.run { groupManager.getGroup(user.primaryGroup) } ?: return data

        return data.copy(
            text = track.getPrevious(group) ?: return data
        )
    }
}
