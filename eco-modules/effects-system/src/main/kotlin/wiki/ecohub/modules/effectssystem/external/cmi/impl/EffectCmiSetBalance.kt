package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import kotlin.math.absoluteValue

/**
 * Sets the player's CMI balance to a specified amount.
 *
 * Registered as the `cmi_set_balance` effect. Reads `amount`.
 */
object EffectCmiSetBalance : Effect<NoCompileData>("cmi_set_balance") {
    override val description = "Sets the player's CMI balance to a specified amount."
    override val categories = setOf("economy")
    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of money!",
            description = "The amount to set the player's balance to. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false
        val balance = user.balance ?: return false

        val delta = config.getDoubleFromExpression("amount", data) - balance

        if (delta > 0) {
            user.deposit(delta)
        } else if (delta < 0) {
            user.withdraw(delta.absoluteValue)
        }

        return true
    }
}
