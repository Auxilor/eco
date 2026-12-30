package wiki.ecohub.modules.effectssystem.external.worldguard.impl

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.bukkit.WorldGuardPlugin
import com.sk89q.worldguard.protection.flags.StateFlag
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `wg_flag`.
 *
 * Passes when a WorldGuard state flag has the given value where the player is standing.
 * Reads `flag` and `state`.
 */
object ConditionWorldGuardFlag : Condition<NoCompileData>("wg_flag") {
    override val description = "Passes when a WorldGuard state flag has the given value where the player is standing."
    override val categories = setOf("world")
    override val additionalInfo = listOf(
        "Requires the WorldGuard plugin.",
        "Works with any state flag, including flags added by other plugins.",
        "For players, region membership is taken into account, as WorldGuard does for build and similar flags.",
        "Use none to check that no region sets the flag and it has no default."
    )

    override val arguments = arguments {
        require(
            name = "flag",
            message = "You must specify the flag!",
            description = "The WorldGuard state flag to check.",
            type = ArgType.STRING,
            example = "pvp"
        )
        optional(
            name = "state",
            description = "The value the flag must have.",
            type = ArgType.STRING,
            default = "allow",
            choices = listOf("allow", "deny", "none")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location
        val flag = WorldGuard.getInstance().flagRegistry.get(config.getString("flag")) as? StateFlag

        if (location == null || flag == null) {
            return false
        }

        val state = WorldGuard.getInstance().platform.regionContainer.createQuery().queryState(
            BukkitAdapter.adapt(location),
            dispatcher.get<Player>()?.let { WorldGuardPlugin.inst().wrapPlayer(it) },
            flag
        ) ?: flag.default

        return (state?.name ?: "none").equals(config.getStringOrNull("state") ?: "allow", ignoreCase = true)
    }
}
