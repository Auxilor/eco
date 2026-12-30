package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.economy.ExternalEconomyService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.math.BigDecimal

/**
 * Passes when the player's economy balance is at or above the minimum.
 *
 * Registered as the `above_balance` condition. Reads `balance`.
 */
object ConditionAboveBalance : Condition<NoCompileData>("above_balance") {
    override val description = "Passes when the player's economy balance is at or above the minimum."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "balance",
            message = "You must specify the minimum balance!",
            description = "The minimum economy balance required.",
            type = ArgType.EXPRESSION,
            example = "%level% * 500"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return ExternalEconomyService.hasAmount(player, BigDecimal.valueOf(config.getDoubleFromExpression("balance", player)))
    }
}
