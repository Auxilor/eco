package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.LandsIntegration
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is standing inside a Lands area where they hold the owner role.
 *
 * Registered as the `in_own_claim` condition.
 */
object ConditionInOwnClaim : Condition<NoCompileData>("in_own_claim") {
    override val description = "Passes when the player is standing inside a Lands area where they hold the owner role."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the Lands plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val location = dispatcher.location ?: return false

        val landsAPI = LandsIntegration.of(plugin)
        val area = landsAPI.getArea(location) ?: return false

        val role = area.getRole(player.uniqueId)

        return role.name.equals("owner", ignoreCase = true)
    }
}
