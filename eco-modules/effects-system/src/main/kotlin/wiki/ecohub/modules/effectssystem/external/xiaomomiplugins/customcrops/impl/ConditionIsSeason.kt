package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customcrops.impl

import net.momirealms.customcrops.api.BukkitCustomCropsPlugin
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
 * Condition `is_season`.
 *
 * Passes when the current world season matches one of the specified seasons.
 * Reads `season` and `seasons`.
 */
object ConditionIsSeason : Condition<NoCompileData>("is_season") {
    override val description = "Passes when the current world season matches one of the specified seasons."
    override val categories = setOf("world")
    override val additionalInfo = listOf("Requires the CustomCrops plugin.")

    override val arguments = arguments {
        require(
            listOf("season", "seasons"),
            "You must specify the season(s)!",
            description = "The season name(s) to check against (e.g. SPRING, SUMMER, AUTUMN, WINTER).",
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
        val season = BukkitCustomCropsPlugin.getInstance().worldManager.getSeason(player.world)

        val seasons = mutableListOf<String>()
        config.getString("season").let { seasons.add(it) }
        seasons.addAll(config.getStrings("seasons"))

        return seasons
            .map { it.uppercase() }
            .contains(season.name.uppercase())
    }
}
