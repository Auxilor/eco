package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

private const val MILLIS_PER_HOUR = 3_600_000.0

/**
 * Passes when the player has played for more than a specified number of hours.
 *
 * Registered as the `cmi_playtime_above` condition. Reads `hours`.
 */
object ConditionCmiPlaytimeAbove : Condition<NoCompileData>("cmi_playtime_above") {
    override val description = "Passes when the player has played for more than a specified number of hours."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "CMI tracks playtime in milliseconds; it is converted to hours before comparing."
    )

    override val arguments = arguments {
        require(
            name = "hours",
            message = "You must specify the number of hours!",
            description = "The number of hours of playtime the player must exceed. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false

        return user.totalPlayTime / MILLIS_PER_HOUR > config.getDoubleFromExpression("hours", player)
    }
}
