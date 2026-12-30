package wiki.ecohub.modules.effectssystem.internal.effect.world

import org.bukkit.Bukkit
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the time of day in the world on the server, affecting every player in it.
 *
 * Reads `time`, `relative` and `world`.
 */
object EffectSetTime : Effect<NoCompileData>("set_time") {
    override val description = "Sets the time of day in the world on the server, affecting every player in it."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "time",
            message = "You must specify the time (ticks: 0=dawn, 6000=noon, 12000=dusk, 18000=midnight)!",
            description = "The time in ticks to set (0=dawn, 6000=noon, 12000=dusk, 18000=midnight). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "6000"
        )
        optional(
            "relative",
            description = "If true, the time is added to the world's current time instead of replacing it.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "world",
            description = "The name of the world to change. Defaults to the world the effect was triggered in.",
            type = ArgType.STRING,
            example = "world_nether"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val worldName = config.getFormattedString("world", data)

        val world = if (worldName.isEmpty()) {
            data.location?.world ?: data.player?.world
        } else {
            Bukkit.getServer().getWorld(worldName)
        } ?: return false

        val time = config.getIntFromExpression("time", data).toLong()
        val relative = config.getBool("relative")

        Bukkit.getServer().runGlobal {
            world.time = if (relative) world.time + time else time
        }

        return true
    }
}
