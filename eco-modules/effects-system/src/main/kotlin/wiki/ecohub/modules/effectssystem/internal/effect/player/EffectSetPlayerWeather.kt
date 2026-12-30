package wiki.ecohub.modules.effectssystem.internal.effect.player

import org.bukkit.WeatherType
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Overrides the weather shown to the player on their client, without affecting the server.
 *
 * Reads `weather` and `reset`.
 */
object EffectSetPlayerWeather : Effect<NoCompileData>("set_player_weather") {
    override val description = "Overrides the weather shown to the player on their client, without affecting the server."
    override val categories = setOf("player", "visual")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "weather",
            message = "You must specify the weather type (clear or downfall)!",
            description = "The client weather to display.",
            type = ArgType.STRING,
            choices = listOf("clear", "downfall")
        )
        optional(
            "reset",
            description = "If true, resets the player's weather back to the server weather.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        if (config.getBool("reset")) {
            player.resetPlayerWeather()
            return true
        }

        val weatherType = when (config.getFormattedString("weather", data).lowercase()) {
            "clear" -> "CLEAR"
            "downfall", "rain", "storm" -> "DOWNFALL"
            else -> return false
        }

        setPlayerWeatherName(player, weatherType)
        return true
    }

    /**
     * Show [player] [weather], such as `CLEAR` or `DOWNFALL`, in any case.
     */
    private fun setPlayerWeatherName(player: Player, weather: String) {
        player.setPlayerWeather(WeatherType.valueOf(weather.uppercase()))
    }
}
