package wiki.ecohub.modules.effectssystem.internal.effect.player

import org.bukkit.GameMode
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the player's gamemode.
 *
 * Reads `gamemode`.
 */
object EffectSetGamemode : Effect<NoCompileData>("set_gamemode") {
    override val description = "Sets the player's gamemode."
    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "gamemode",
            message = "You must specify the gamemode!",
            description = "The gamemode to put the player into.",
            type = ArgType.STRING,
            enumClass = GameMode::class,
            example = "CREATIVE"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val gamemode = enumValueOfOrNull<GameMode>(
            config.getFormattedString("gamemode", data).uppercase()
        ) ?: return false

        player.gameMode = gamemode

        return true
    }
}
