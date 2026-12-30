package wiki.ecohub.modules.effectssystem.external.ultimatemobcoins.impl

import nl.chimpgamer.ultimatemobcoins.paper.UltimateMobCoinsPlugin
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.math.MathContext

private const val PRECISION = 3

/**
 * Effect `give_mob_coins`.
 *
 * Gives the player a specified amount of UltimateMobCoins.
 * Reads `amount`.
 */
class EffectGiveMobCoins(private val plugin: UltimateMobCoinsPlugin) : Effect<NoCompileData>("give_mob_coins") {
    override val description = "Gives the player a specified amount of UltimateMobCoins."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of mobcoins to give!",
            description = "The amount of mob coins to give the player. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val user = plugin.userManager.getIfLoaded(player) ?: return false
        val amount = config.getDoubleFromExpression("amount", data)
        plugin.userManager.depositCoinsAsync(user, amount.toBigDecimal(MathContext(PRECISION)))
        return true
    }
}
