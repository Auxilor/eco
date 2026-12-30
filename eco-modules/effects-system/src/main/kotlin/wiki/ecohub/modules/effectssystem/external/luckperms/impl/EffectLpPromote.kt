package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.getContexts
import wiki.ecohub.modules.effectssystem.external.luckperms.getTrack
import wiki.ecohub.modules.effectssystem.external.luckperms.modifyUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Promotes the player along a LuckPerms track.
 *
 * Registered as the `lp_promote` effect. Reads `track` and `contexts`.
 */
object EffectLpPromote : Effect<NoCompileData>("lp_promote") {
    override val description = "Promotes the player along a LuckPerms track."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Saves asynchronously, so the change is not visible immediately.",
        "Does nothing if the track is not loaded, or if the player is already in the last group of the track."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "track",
            message = "You must specify the track!",
            description = "The name of the LuckPerms track to promote along.",
            type = ArgType.STRING,
            example = "ranks"
        )
        optional(
            "contexts",
            description = "The LuckPerms contexts to promote in, as a list of key=value entries.",
            type = ArgType.STRING_LIST,
            default = "[]",
            example = listOf("server=survival")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val track = getTrack(config.getString("track")) ?: return false
        val contexts = config.getContexts("contexts")

        return modifyUser(player) { user ->
            track.promote(user, contexts)
        }
    }
}
