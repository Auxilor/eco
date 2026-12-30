package wiki.ecohub.modules.afk.provider

import com.earth2me.essentials.Essentials
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import wiki.ecohub.provider.protection.AFKProvider

/**
 * AFK provider backed by EssentialsX.
 *
 * A player is AFK when their Essentials user reports AFK; players with no Essentials user are not AFK.
 */
class AFKProviderEssentials : AFKProvider {
    private val ess = JavaPlugin.getPlugin(Essentials::class.java)

    override fun isAfk(player: Player): Boolean = ess.getUser(player) != null && ess.getUser(player).isAfk
}
