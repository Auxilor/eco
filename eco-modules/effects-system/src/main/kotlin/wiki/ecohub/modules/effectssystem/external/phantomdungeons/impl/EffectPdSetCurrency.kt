package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.economyApi
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.logFailure
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `pd_set_currency`.
 *
 * Sets the player's balance of a PhantomDungeons currency.
 * Reads `currency` and `amount`.
 */
object EffectPdSetCurrency : Effect<NoCompileData>("pd_set_currency") {
    override val description = "Sets the player's balance of a PhantomDungeons currency."
    override val categories = setOf("economy")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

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
            message = "You must specify the amount to set!",
            description = "The new balance.",
            type = ArgType.EXPRESSION,
            example = "100"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val api = economyApi ?: return false
        val currency = config.getString("currency")
        val amount = config.getDoubleFromExpression("amount", data)

        if (amount < 0 || !api.currencyExists(currency)) {
            return false
        }

        api.setBalance(player, currency, amount).logFailure(id)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        context.checkId(element = this, param = "currency", id = config.getString("currency"), validIds = economyApi?.allCurrencies)
        return NoCompileData
    }
}
