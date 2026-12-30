package wiki.ecohub.modules.effectssystem.internal.condition.player

import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is in the specified gamemode.
 *
 * Registered as the `in_gamemode` condition. Reads `gamemode`.
 */
object ConditionInGamemode : Condition<NoCompileData>("in_gamemode") {
    override val description = "Passes when the player is in the specified gamemode."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "gamemode",
            message = "You must specify the gamemode!",
            description = "The gamemode name.",
            type = ArgType.STRING,
            enumClass = GameMode::class
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.gameMode.name.equals(config.getString("gamemode"), ignoreCase = true)
    }
}
