package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.LandsIntegration
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player holds one of the specified roles in the Lands area at their current location.
 *
 * Registered as the `has_lands_role` condition. Reads `roles`.
 */
object ConditionHasLandsRole : Condition<NoCompileData>("has_lands_role") {
    override val description = "Passes when the player holds one of the specified roles in the Lands area at their current location."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the Lands plugin.")

    override val arguments = arguments {
        require(
            name = "roles",
            message = "You must specify the roles!",
            description = "A list of Lands role names to check against (e.g. owner, member).",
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
        val location = dispatcher.location ?: return false
        val area = LandsIntegration.of(plugin).getArea(location) ?: return false
        val roleName = area.getRole(player.uniqueId).name

        return config.getStrings("roles").any {
            it.equals(roleName, ignoreCase = true)
        }
    }
}
