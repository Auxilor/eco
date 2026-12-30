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
 * Sets the weather in the world on the server, affecting every player in it.
 *
 * Reads `weather`, `duration` and `world`.
 */
object EffectSetWeather : Effect<NoCompileData>("set_weather") {
    override val description = "Sets the weather in the world on the server, affecting every player in it."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "weather",
            message = "You must specify the weather type (clear, rain or thunder)!",
            description = "The weather to set on the server.",
            type = ArgType.STRING,
            choices = listOf("clear", "rain", "thunder")
        )
        optional(
            "duration",
            description = "How long the weather lasts, in ticks. Defaults to the server's own choice. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "6000"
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

        val (storm, thundering) = when (config.getFormattedString("weather", data).lowercase()) {
            "clear", "sun" -> false to false
            "rain", "downfall", "storm" -> true to false
            "thunder" -> true to true
            else -> return false
        }

        val duration = if (config.has("duration")) config.getIntFromExpression("duration", data) else null

        Bukkit.getServer().runGlobal {
            world.setStorm(storm)
            world.isThundering = thundering

            if (duration != null) {
                world.weatherDuration = duration
                world.thunderDuration = duration
            }
        }

        return true
    }
}
