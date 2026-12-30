package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Passes when the player has one of the specified CMI ranks.
 *
 * Registered as the `cmi_has_rank` condition. Reads `rank`.
 */
object ConditionCmiHasRank : Condition<NoCompileData>("cmi_has_rank") {
    override val description = "Passes when the player has one of the specified CMI ranks."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    override val arguments = arguments {
        require(
            name = "rank",
            message = "You must specify the rank names!",
            description = "The CMI rank name(s) to check against. Matched case-insensitively.",
            type = ArgType.STRING_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false
        val rank = user.rank?.name ?: return false

        return config.getStrings("rank").containsIgnoreCase(rank)
    }
}
