package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.api.BukkitHuskTownsAPI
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
 * Passes when the player holds one of the specified roles in their HuskTowns town.
 *
 * Registered as the `has_town_role` condition. Reads `roles`.
 */
object ConditionHasTownRole : Condition<NoCompileData>("has_town_role") {
    override val description = "Passes when the player holds one of the specified roles in their HuskTowns town."
    override val categories = setOf("world", "player")
    override val additionalInfo = listOf("Requires the HuskTowns plugin.")

    override val arguments = arguments {
        require(
            name = "roles",
            message = "You must specify the roles!",
            description = "A list of HuskTowns town role names to check against (e.g. mayor, resident).",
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
        val role = BukkitHuskTownsAPI.getInstance().getUserTown(player).orElse(null)?.role?.name ?: return false

        return config.getStrings("roles")
            .containsIgnoreCase(role)
    }
}
