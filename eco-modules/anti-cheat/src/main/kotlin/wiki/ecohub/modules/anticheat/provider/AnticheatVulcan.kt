package wiki.ecohub.modules.anticheat.provider

import me.frep.vulcan.api.event.VulcanFlagEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.provider.protection.AnticheatProvider
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Anticheat provider for Vulcan.
 *
 * Exempted players have every Vulcan flag event cancelled until they are unexempted.
 */
class AnticheatVulcan : AnticheatProvider, Listener {
    private val exempt: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    override fun exempt(player: Player) {
        exempt.add(player.uniqueId)
    }

    override fun unexempt(player: Player) {
        exempt.remove(player.uniqueId)
    }

    /**
     * Cancels violations of exempt players.
     *
     * @param event The violation.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onViolate(event: VulcanFlagEvent) {
        if (!exempt.contains(event.player.uniqueId)) {
            return
        }
        event.isCancelled = true
    }
}
