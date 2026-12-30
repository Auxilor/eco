package wiki.ecohub.game.entity.player

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.data.profile.PlayerProfile
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.provider.economy.ExternalEconomyService
import java.math.BigDecimal
import wiki.ecohub.core.plugin as eco

/**
 * Run [block] on the region owning this player, as a task of [plugin], or now if they are
 * offline and so have no region. Always inline off Folia.
 */
inline fun OfflinePlayer.runOwnedIfOnline(plugin: EcoPlugin = eco, crossinline block: () -> Unit) {
    val online = player

    if (online == null) {
        block()
    } else {
        online.runOwned(plugin, block)
    }
}

/** @see PlayerProfile.load */
val OfflinePlayer.profile: PlayerProfile
    get() = PlayerProfile.load(this)

/**
 * The health stored in this player's eco profile, readable while they are offline, in half-hearts.
 *
 * This is only as recent as the last call to [saveHealth]; it is never refreshed automatically.
 * Defaults to 20.0 if no health has ever been saved for the player.
 *
 * @see PlayerUtils.getSavedHealth
 */
val OfflinePlayer.savedHealth: Double
    get() = PlayerUtils.getSavedHealth(this)

/**
 * The player's balance.
 *
 * Setting this gives or removes the difference between the current and the new balance;
 * setting a value of zero or below empties the balance instead.
 *
 * @see ExternalEconomyService.getBalance
 * @see ExternalEconomyService.giveMoney
 * @see ExternalEconomyService.removeMoney
 */
var OfflinePlayer.balance: Double
    get() = ExternalEconomyService.getBalance(this).toDouble()
    set(value) {
        if (value <= 0) {
            ExternalEconomyService.removeMoney(this, BigDecimal.valueOf(this.balance))
            return
        }

        val diff = this.balance - value

        if (diff > 0) {
            ExternalEconomyService.removeMoney(this, BigDecimal.valueOf(diff))
        } else if (diff < 0) {
            ExternalEconomyService.giveMoney(this, BigDecimal.valueOf(-diff))
        }
    }

/**
 * The player called [name], matched without regard to case, if they are online or have joined
 * before.
 *
 * `Bukkit.getOfflinePlayer(String)` makes up an account for a name nobody has used, and can wait
 * on the network to do it. This only reads what the server already has: the online players, then
 * its name cache on Paper, then its saved players, so a typo gives null. The saved players are
 * read when the name cache misses, as Paper drops players from it who have not joined for a while.
 *
 * @param name The name.
 * @return The player, or null.
 */
fun findKnownPlayer(name: String): OfflinePlayer? {
    Bukkit.getServer().getPlayerExact(name)?.let { return it }

    val cached = if (Prerequisite.HAS_PAPER.isMet) Bukkit.getServer().getOfflinePlayerIfCached(name) else null
    val saved = cached ?: Bukkit.getServer().offlinePlayers.firstOrNull { it.name.equals(name, ignoreCase = true) }

    return saved?.takeIf { it.hasPlayedBefore() }
}
