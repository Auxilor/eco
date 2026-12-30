package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.LandsIntegration
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Adds money to the Lands balance of the land at the trigger location.
 *
 * Registered as the `give_lands_balance` effect. Reads `amount` and `only_trusted`.
 */
object EffectGiveLandsBalance : Effect<NoCompileData>("give_lands_balance") {
    override val description = "Adds money to the Lands balance of the land at the trigger location."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of money to give!",
            description = "The amount to add to the land's balance. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "only_trusted",
            description = "Whether to restrict the effect to trusted land members. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = data.location ?: return false

        val landsAPI = LandsIntegration.of(plugin)
        val area = landsAPI.getArea(location) ?: return false

        val onlyTrusted = config.getOrElse("only_trusted", true) { getBool(it) }
        if (onlyTrusted && !area.isTrusted(player.uniqueId)) {
            return false
        }

        val amount = config.getDoubleFromExpression("amount", data)
        area.land.balance += amount

        return true
    }
}
