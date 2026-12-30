package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.utils.EconomyUtils
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `has_edprison_economy`.
 *
 * Passes when the player has at least the specified amount of a given EDPrisonCore currency.
 * Reads `type` and `amount`.
 */
object ConditionHasEdPrisonCurrency : Condition<String?>("has_edprison_economy") {
    override val description = "Passes when the player has at least the specified amount of a given EDPrisonCore currency."
    override val categories = setOf("economy", "player")
    override val additionalInfo = listOf("Requires the EDPrisonCore plugin.")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the economy type!",
            description = "The EDPrisonCore economy/currency type to check.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the level!",
            description = "The minimum amount of the currency the player must have.",
            type = ArgType.EXPRESSION
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: String?
    ): Boolean {
        val player = dispatcher.get<Player>()?.uniqueId ?: return false
        val amount = config.getInt("amount")
        val currency = config.getString("type")

        return EconomyUtils.getEco(player, currency) >= amount
    }

    override fun makeCompileData(config: Config, context: ViolationContext): String? {
        val currency = config.getString("type")
        val validCurrencies = EconomyUtils.getAllEconomies()

        if (currency !in validCurrencies) {
            context.log(
                this,
                ConfigViolation(
                    param = "type",
                    message = "You must specify the type of economy to give! Valid currencies are: ${
                        validCurrencies.joinToString(
                            ", "
                        )
                    }"
                )
            )
            return null
        }
        return currency
    }
}
