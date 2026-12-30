package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import me.jadenp.notbounties.data.Whitelist
import me.jadenp.notbounties.utils.BountyManager
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.TreeSet

/**
 * Effect `nb_add_bounty`.
 *
 * Adds a NotBounties bounty on the player, set by the console.
 * Reads `amount`.
 */
object EffectNbAddBounty : Effect<NoCompileData>("nb_add_bounty") {
    override val description = "Adds a NotBounties bounty on the player, set by the console."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires the NotBounties plugin.")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The amount to add to the bounty on the player.",
            type = ArgType.EXPRESSION,
            example = "%level% * 100"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val amount = config.getDoubleFromExpression("amount", data)

        if (amount <= 0) {
            return false
        }

        BountyManager.addBounty(player, amount, emptyList(), Whitelist(TreeSet(), false))

        return true
    }
}
