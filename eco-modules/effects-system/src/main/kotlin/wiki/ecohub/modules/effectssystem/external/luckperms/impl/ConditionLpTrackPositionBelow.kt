package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.getTrack
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the primary group of the player is at or below the specified position in a LuckPerms track.
 *
 * Registered as the `lp_track_position_below` condition. Reads `track` and `position`.
 */
object ConditionLpTrackPositionBelow : Condition<NoCompileData>("lp_track_position_below") {
    override val description =
        "Passes when the primary group of the player is at or below the specified position in a LuckPerms track."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Positions start at 0, which is the first group in the track.",
        "Fails if the track is not loaded or if the primary group is not in the track."
    )

    override val arguments = arguments {
        require(
            name = "track",
            message = "You must specify the track!",
            description = "The name of the LuckPerms track.",
            type = ArgType.STRING,
            example = "ranks"
        )
        require(
            name = "position",
            message = "You must specify the maximum position!",
            description = "The maximum position in the track.",
            type = ArgType.EXPRESSION,
            example = "2"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = player.lpUser ?: return false
        val track = getTrack(config.getString("track")) ?: return false

        val position = track.groups.indexOfFirst { it.equals(user.primaryGroup, ignoreCase = true) }

        if (position < 0) {
            return false
        }

        return position <= config.getIntFromExpression("position", player)
    }
}
