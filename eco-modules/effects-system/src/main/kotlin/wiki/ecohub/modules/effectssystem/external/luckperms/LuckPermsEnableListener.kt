package wiki.ecohub.modules.effectssystem.external.luckperms

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginEnableEvent
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Subscribes to LuckPerms' events once its API is there, as eco can enable before LuckPerms does.
 */
internal class LuckPermsEnableListener(private val plugin: EcoPlugin) : Listener {
    private var isSubscribed = false

    /**
     * Subscribe now if LuckPerms is already enabled.
     */
    fun subscribe() {
        if (isSubscribed) {
            return
        }

        val luckPerms = LuckPermsManager.luckPerms ?: return

        isSubscribed = true
        LuckPermsEventListener.register(luckPerms, plugin)
    }

    /**
     * Subscribes when LuckPerms enables.
     *
     * @param event The event.
     */
    @EventHandler
    fun onEnable(event: PluginEnableEvent) {
        if (event.plugin.name.equals("LuckPerms", ignoreCase = true)) {
            subscribe()
        }
    }
}
