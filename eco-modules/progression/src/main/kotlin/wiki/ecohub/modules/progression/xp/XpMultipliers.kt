package wiki.ecohub.modules.progression.xp

import org.bukkit.entity.Player
import wiki.ecohub.core.platform.highestNumericalPermission
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import java.time.Duration
import java.util.UUID

/**
 * XP multipliers granted by permission, shared by every levelling plugin.
 *
 * Each plugin's nodes sit under its own `<plugin id>.xpmultiplier`, declared in its own
 * `plugin.yml`: `quadruple`, `triple`, `double` and `50percent` give fixed multipliers, and a
 * number gives that percentage on top, so `ecoskills.xpmultiplier.150` is 2.5x. Granting one
 * plugin's multiplier never grants another's.
 */
object XpMultipliers {
    private const val PERCENT = 100.0

    private val FIXED = listOf(
        "quadruple" to 4.0,
        "triple" to 3.0,
        "double" to 2.0,
        "50percent" to 1.5
    )

    private val cache = EcoCache.builder<Pair<UUID, String>, Double>()
        .expireAfterWrite(Duration.ofSeconds(10))
        .build()

    /**
     * The XP multiplier [player] has from [plugin]'s permissions, cached for ten seconds.
     *
     * @param player The player.
     * @param plugin The plugin whose nodes are read.
     * @return The multiplier, 1 when none is granted.
     */
    @JvmStatic
    fun multiplierOf(player: Player, plugin: EcoPlugin): Double {
        val prefix = "${plugin.getID()}.xpmultiplier"
        return cache.get(player.uniqueId to prefix) { compute(player, prefix) }
    }

    private fun compute(player: Player, prefix: String): Double =
        FIXED.firstOrNull { (node, _) -> player.hasPermission("$prefix.$node") }?.second
            ?: 1 + player.highestNumericalPermission(prefix, 0.0) / PERCENT
}
