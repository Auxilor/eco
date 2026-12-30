package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.notbounties.totalBounty
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `nb_bounty_below`.
 *
 * Passes when the total NotBounties bounty on the player is less than the specified amount.
 * Reads `amount`.
 */
object ConditionNbBountyBelow : Condition<NoCompileData>("nb_bounty_below") {
    override val description = "Passes when the total NotBounties bounty on the player is less than the specified amount."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the NotBounties plugin.",
        "A player with no bounty has a total bounty of 0."
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The amount the total bounty must be less than.",
            type = ArgType.EXPRESSION,
            example = "1000"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.totalBounty < config.getDoubleFromExpression("amount", player)
    }
}
