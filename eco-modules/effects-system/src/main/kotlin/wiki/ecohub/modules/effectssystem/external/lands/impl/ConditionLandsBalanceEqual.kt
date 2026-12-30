package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.LandsIntegration
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the land balance at the player's location is exactly equal to the specified amount.
 *
 * Registered as the `lands_balance_equal` condition. Reads `amount`.
 */
object ConditionLandsBalanceEqual : Condition<NoCompileData>("lands_balance_equal") {
    override val description = "Passes when the land balance at the player's location is exactly equal to the specified amount."
    override val categories = setOf("economy", "world")
    override val additionalInfo = listOf("Requires the Lands plugin.")

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The exact land balance required.",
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
        val location = dispatcher.location ?: return false
        val area = LandsIntegration.of(plugin).getArea(location) ?: return false

        val balance = area.land.balance
        val required = config.getDoubleFromExpression("amount", player)

        return balance == required
    }
}
