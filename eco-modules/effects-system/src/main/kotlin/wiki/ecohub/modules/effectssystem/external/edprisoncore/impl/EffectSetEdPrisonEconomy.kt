package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.utils.EconomyUtils
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `set_edprison_economy`.
 *
 * Sets the player's EdPrison economy balance for a given currency to a specific value.
 * Reads `type` and `amount`.
 */
object EffectSetEdPrisonEconomy : Effect<String?>("set_edprison_economy") {
    override val description = "Sets the player's EdPrison economy balance for a given currency to a specific value."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of economy to give!",
            description = "The EdPrison economy currency ID to set.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of economy to give!",
            description = "The value to set the economy balance to. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: String?): Boolean {
        val player = data.player ?: return false
        val uuid = player.uniqueId
        val currency = compileData ?: return false
        val amount = config.getDoubleFromExpression("amount", data)

        EconomyUtils.setEco(uuid, currency, amount)

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): String? {
        val currency = config.getString("type")
        val validCurrencies = EconomyUtils.getAllEconomies()

        if (currency !in validCurrencies) {
            context.log(
                this,
                ConfigViolation(
                    param = "type",
                    message = "You must specify the type of economy to give! Valid currencies are: ${validCurrencies.joinToString(", ")}"
                )
            )
            return null
        }
        return currency
    }
}
