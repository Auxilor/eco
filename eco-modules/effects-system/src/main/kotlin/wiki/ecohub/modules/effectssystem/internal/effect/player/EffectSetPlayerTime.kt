package wiki.ecohub.modules.effectssystem.internal.effect.player

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Overrides the time of day shown to the player on their client, without affecting the server.
 *
 * Reads `time`, `relative` and `reset`.
 */
object EffectSetPlayerTime : Effect<NoCompileData>("set_player_time") {
    override val description = "Overrides the time of day shown to the player on their client, without affecting the server."
    override val categories = setOf("player", "visual")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "time",
            message = "You must specify the time (ticks: 0=dawn, 6000=noon, 12000=dusk, 18000=midnight)!",
            description = "The time in ticks to display (0=dawn, 6000=noon, 12000=dusk, 18000=midnight). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%player_level% * 1000"
        )
        optional(
            "relative",
            description = "If true, the time is applied relative to the world's current time instead of as a fixed value.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "reset",
            description = "If true, resets the player's time back to the server time.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        if (config.getBool("reset")) {
            player.resetPlayerTime()
            return true
        }

        val time = config.getIntFromExpression("time", data).toLong()
        val relative = config.getBool("relative")

        player.setPlayerTime(time, relative)
        return true
    }
}
