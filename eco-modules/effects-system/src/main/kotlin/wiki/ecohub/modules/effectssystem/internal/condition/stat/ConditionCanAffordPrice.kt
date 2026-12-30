package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.Prices
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player can afford the specified price.
 *
 * Registered as the `can_afford_price` condition. Reads `value` and `type`.
 */
object ConditionCanAffordPrice : Condition<Price>("can_afford_price") {
    override val description = "Passes when the player can afford the specified price."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "value",
            message = "You must specify the value of the price!",
            description = "The amount or expression for the price value.",
            type = ArgType.EXPRESSION,
            example = "%level% * 100"
        )
        require(
            name = "type",
            message = "You must specify the type of price (coins, xpl, etc.)!",
            description = "The price type identifier (e.g. coins, xpl).",
            type = ArgType.STRING,
            example = "coins"
        )
    }

    override fun isMet(dispatcher: Dispatcher<*>, config: Config, holder: ProvidedHolder, compileData: Price): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return compileData.canAfford(player)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Price {
        return Prices.create(
            expression = config.getString("value"),
            priceName = config.getString("type"),
            context = config.toPlaceholderContext()
        )
    }
}
