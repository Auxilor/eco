package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.event.LuckPermsEvent
import net.luckperms.api.event.track.mutate.TrackMutateEvent
import net.luckperms.api.event.user.track.UserTrackEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.asLuckPermsEvent
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the LuckPerms track involved in the trigger is one of the given tracks.
 *
 * Registered as the `lp_track` filter. Reads the `lp_track` key as the filter value.
 */
object FilterLpTrack : Filter<NoCompileData, Collection<String>>("lp_track") {
    override val description = "Matches when the LuckPerms track involved in the trigger is one of the given tracks."
    override val categories = setOf("permission")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Fails when the trigger has no LuckPerms track attached to it."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event.asLuckPermsEvent<LuckPermsEvent>() ?: return false
        val track = trackName(event) ?: return false

        return value.containsIgnoreCase(track)
    }

    /**
     * The track name [event] relates to, if there is one.
     */
    private fun trackName(event: LuckPermsEvent): String? = when (event) {
        is UserTrackEvent -> event.track.name
        is TrackMutateEvent -> event.track.name
        else -> null
    }
}
