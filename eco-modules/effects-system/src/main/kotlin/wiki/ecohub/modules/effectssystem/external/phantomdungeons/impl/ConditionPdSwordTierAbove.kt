package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.swordApi
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `pd_sword_tier_above`.
 *
 * Passes when the tier of the player's PhantomDungeons sword is at least the specified tier.
 * Reads `tier`.
 */
object ConditionPdSwordTierAbove : Condition<NoCompileData>("pd_sword_tier_above") {
    override val description = "Passes when the tier of the player's PhantomDungeons sword is at least the specified tier."
    override val categories = setOf("player", "item")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val arguments = arguments {
        require(
            name = "tier",
            message = "You must specify the tier!",
            description = "The minimum sword tier.",
            type = ArgType.EXPRESSION,
            example = "2"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val api = swordApi ?: return false
        val sword = api.findPlayerSword(player) ?: return false

        return api.getSwordTier(sword) >= config.getDoubleFromExpression("tier", player)
    }
}
