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
 * Effect `give_edprison_economy`.
 *
 * Gives the player a specified amount of an EdPrison economy currency.
 * Reads `type` and `amount`.
 */
object EffectGiveEdPrisonEconomy : Effect<String?>("give_edprison_economy") {
    override val description = "Gives the player a specified amount of an EdPrison economy currency."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of economy to give!",
            description = "The EdPrison economy currency ID to give.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount of economy to give!",
            description = "The amount of currency to give. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: String?): Boolean {
        val player = data.player ?: return false
        val uuid = player.uniqueId

        val currency = config.getString("type")
        val amount = config.getDoubleFromExpression("amount", data)

        EconomyUtils.addEconomy(uuid, currency, amount)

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
