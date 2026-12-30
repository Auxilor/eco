package wiki.ecohub.modules.effectssystem.external.notbounties.impl

import me.jadenp.notbounties.utils.BountyManager
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `nb_has_bounty`.
 *
 * Passes when the player has a NotBounties bounty on them.
 */
object ConditionNbHasBounty : Condition<NoCompileData>("nb_has_bounty") {
    override val description = "Passes when the player has a NotBounties bounty on them."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires the NotBounties plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return BountyManager.hasBounty(player.uniqueId)
    }
}
