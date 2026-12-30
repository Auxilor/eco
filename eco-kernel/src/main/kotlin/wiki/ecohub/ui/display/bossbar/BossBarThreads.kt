package wiki.ecohub.ui.display.bossbar

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.ownsGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.isReachable
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.core.plugin as eco
import net.kyori.adventure.bossbar.BossBar

/**
 * Show or hide [bar] for this player on the thread that owns them: their region on Folia, the
 * main thread elsewhere. Callers may be on any thread, including async ones.
 */
internal fun Player.setBossBarShown(bar: BossBar, shown: Boolean, plugin: EcoPlugin = eco) {
    val apply = {
        if (shown) asAudience().showBossBar(bar) else asAudience().hideBossBar(bar)
    }

    if (isReachable() && (Platform.current.isFolia || Bukkit.getServer().ownsGlobal())) {
        apply()
    } else if (plugin.isEnabled) {
        plugin.scheduler.onEntity(this).run { apply() }
    }
}
