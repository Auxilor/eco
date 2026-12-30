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
 * Effect `take_mob_coins`.
 *
 * Removes a specified amount of UltimateMobCoins from the player.
 * Reads `amount`.
 */
class EffectTakeMobCoins(private val plugin: UltimateMobCoinsPlugin) : Effect<NoCompileData>("take_mob_coins") {
    override val description = "Removes a specified amount of UltimateMobCoins from the player."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of mobcoins to take!",
            description = "The amount of mob coins to remove from the player. Supports expressions.",
            type = ArgType.EXPRESSION
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val user = plugin.userManager.getIfLoaded(player) ?: return false
        val amount = config.getDoubleFromExpression("amount", data)
        plugin.userManager.withdrawCoinsAsync(user, amount.toBigDecimal(MathContext(PRECISION)))
        return true
    }
}
