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

/**
 * Adds money to the player's CMI balance.
 *
 * Registered as the `cmi_give_balance` effect. Reads `amount`.
 */
object EffectCmiGiveBalance : Effect<NoCompileData>("cmi_give_balance") {
    override val description = "Adds money to the player's CMI balance."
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
            message = "You must specify the amount of money to give!",
            description = "The amount of money to add to the player's balance. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false

        user.deposit(config.getDoubleFromExpression("amount", data))

        return true
    }
}
