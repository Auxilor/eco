package wiki.ecohub.game.entity.player

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import com.google.common.collect.Maps
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.potion.PotionEffectType
import org.bukkit.scoreboard.Scoreboard
import org.bukkit.scoreboard.Team
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.game.entity.player.TeamUtils.fromChatColor

/**
 * Utilities / API methods for teams.
 */
object TeamUtils {
    /**
     * All chat color teams, keyed by the color they apply.
     */
    private val CHAT_COLOR_TEAMS: BiMap<ChatColor, Team> = Maps.synchronizedBiMap(HashBiMap.create())

    /**
     * The server scoreboard, on which the color teams are registered.
     *
     * Resolved lazily, on first use, rather than eagerly when [TeamUtils] loads, so that merely
     * loading [TeamUtils] cannot fail on a server with no scoreboard manager. The lazy delegate
     * is synchronized, so this is a race-free singleton.
     *
     * This is only read past the [FoliaSupport.requireSupported] gate in [fromChatColor]. On
     * Folia that gate throws before the scoreboard is ever resolved, so it is never resolved
     * there, and cannot throw during any class's `<clinit>`.
     */
    private val scoreboard: Scoreboard by lazy {
        Bukkit.getScoreboardManager().mainScoreboard
    }

    /**
     * Implementation notes:
     * - `if (!Platform.current.isFolia)`: Chat colour teams are not supported on Folia (see fromChatColor's requireSupported
     *   gate), so this pre-population must not run there: calling fromChatColor per
     *   colour would throw from inside <clinit>, which the JVM wraps as an
     *   ExceptionInInitializerError, permanently poisoning this class for every future
     *   caller with NoClassDefFoundError instead of the intended clean, single-warning,
     *   per-call UnsupportedOperationException. Gating here, directly on the same
     *   Prerequisite that FoliaSupport itself gates on, keeps this init block a no-op on
     *   Folia while leaving Paper and Spigot (where HAS_FOLIA.isMet() is false) running the
     *   exact same loop, over the exact same colours, in the exact same order, as before.
     */
    init {
        if (!Platform.current.isFolia) {
            for (value in ChatColor.entries) {
                if (!value.isColor) {
                    continue
                }
                fromChatColor(value)
            }
        }
    }

    /**
     * Get team from [ChatColor].
     *
     * For [PotionEffectType.GLOWING].
     *
     * Teams are named `EC-` followed by the colour's name, and live on the main server
     * scoreboard. They are created on first use, then reused, and a team for every colour is
     * registered when this class loads. Only actual colours are supported, not formatting codes.
     *
     * @param color The color to find the team for.
     * @return The team, which has its colour set to the given colour.
     */
    @JvmStatic
    fun fromChatColor(color: ChatColor): Team {
        FoliaSupport.requireSupported("Chat colour teams")

        CHAT_COLOR_TEAMS[color]?.let { return it }

        val name = "EC-" + color.name
        val team = scoreboard.getTeam(name) ?: scoreboard.registerNewTeam(name)

        team.color = color
        CHAT_COLOR_TEAMS.forcePut(color, team)

        return team
    }
}
