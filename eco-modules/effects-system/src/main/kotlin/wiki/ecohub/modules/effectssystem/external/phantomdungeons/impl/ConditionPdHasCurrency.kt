package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.economyApi
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `pd_has_currency`.
 *
 * Passes when the player has at least the specified amount of a PhantomDungeons currency.
 * Reads `currency` and `amount`.
 */
object ConditionPdHasCurrency : Condition<NoCompileData>("pd_has_currency") {
    override val description = "Passes when the player has at least the specified amount of a PhantomDungeons currency."
    override val categories = setOf("economy", "player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val arguments = arguments {
        require(
            name = "currency",
            message = "You must specify the currency!",
            description = "The PhantomDungeons currency ID.",
            type = ArgType.STRING,
            example = "money"
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The minimum balance.",
            type = ArgType.EXPRESSION,
            example = "100"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val api = economyApi ?: return false

        return api.getBalance(player, config.getString("currency")) >= config.getDoubleFromExpression("amount", player)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        context.checkId(element = this, param = "currency", id = config.getString("currency"), validIds = economyApi?.allCurrencies)
        return NoCompileData
    }
}
