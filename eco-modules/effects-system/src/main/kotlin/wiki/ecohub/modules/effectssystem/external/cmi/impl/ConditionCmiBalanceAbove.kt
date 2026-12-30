package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import com.Zrips.CMI.events.CMIUserBalanceChangeEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the player's CMI balance is above a specified amount.
 *
 * Registered as the `cmi_balance_above` condition. Reads `amount` and `world`.
 */
object ConditionCmiBalanceAbove : Condition<NoCompileData>("cmi_balance_above") {
    override val description = "Passes when the player's CMI balance is above a specified amount."
    override val categories = setOf("economy", "player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of money!",
            description = "The amount of money the player's balance must exceed. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "world",
            description = "The world to read the balance from, for per-world economies. " +
                    "Defaults to the player's global balance.",
            type = ArgType.STRING
        )
    }

    /**
     * Handles `CMIUserBalanceChangeEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handle(event: CMIUserBalanceChangeEvent) {
        val player = event.user?.player
        player?.run { toDispatcher().updateEffects() }
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false

        val world = config.getStringOrNull("world")
        val balance = (if (world.isNullOrEmpty()) user.balance else user.getBalance(world)) ?: return false

        return balance > config.getDoubleFromExpression("amount", player)
    }
}
