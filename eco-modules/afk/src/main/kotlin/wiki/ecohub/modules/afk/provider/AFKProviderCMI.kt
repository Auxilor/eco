package wiki.ecohub.modules.afk.provider

import com.Zrips.CMI.CMI
import org.bukkit.entity.Player
import wiki.ecohub.provider.protection.AFKProvider

/**
 * AFK provider backed by CMI.
 *
 * A player is AFK when their CMI user reports AFK; players with no CMI user are not AFK.
 */
class AFKProviderCMI : AFKProvider {
    override fun isAfk(player: Player): Boolean = CMI.getInstance().playerManager.getUser(player)?.isAfk == true
}
