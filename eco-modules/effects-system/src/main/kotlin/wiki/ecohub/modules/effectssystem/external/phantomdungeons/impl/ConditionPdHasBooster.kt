package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.boostersApi
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `pd_has_booster`.
 *
 * Passes when the player has an active PhantomDungeons booster of the specified type.
 * Reads `booster`.
 */
object ConditionPdHasBooster : Condition<NoCompileData>("pd_has_booster") {
    override val description = "Passes when the player has an active PhantomDungeons booster of the specified type."
    override val categories = setOf("economy", "player")
    override val additionalInfo = listOf("Requires PhantomDungeons to be installed.")

    override val arguments = arguments {
        require(
            name = "booster",
            message = "You must specify the booster type!",
            description = "The PhantomDungeons booster type, such as a currency ID or damage.",
            type = ArgType.STRING,
            example = "money"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val api = boostersApi ?: return false

        return api.hasBooster(player, config.getString("booster"))
    }
}
