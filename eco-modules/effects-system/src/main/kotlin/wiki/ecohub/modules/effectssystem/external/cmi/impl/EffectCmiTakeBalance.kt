package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes money from the player's CMI balance.
 *
 * Registered as the `cmi_take_balance` effect. Reads `amount` and `require_balance`.
 */
object EffectCmiTakeBalance : Effect<NoCompileData>("cmi_take_balance") {
    override val description = "Removes money from the player's CMI balance."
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
            message = "You must specify the amount of money to take!",
            description = "The amount of money to remove from the player's balance. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "require_balance",
            description = "Whether the player must be able to afford the full amount. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false

        val amount = config.getDoubleFromExpression("amount", data)
        val requireBalance = config.getOrElse("require_balance", true) { getBool(it) }

        if (requireBalance && !user.has(amount)) {
            return false
        }

        user.withdraw(amount)

        return true
    }
}
