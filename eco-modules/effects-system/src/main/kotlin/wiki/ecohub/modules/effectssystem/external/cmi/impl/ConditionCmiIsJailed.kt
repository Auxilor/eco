package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import com.Zrips.CMI.events.CMIPlayerJailEvent
import com.Zrips.CMI.events.CMIPlayerUnjailEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the player is in jail.
 *
 * Registered as the `cmi_is_jailed` condition.
 */
object ConditionCmiIsJailed : Condition<NoCompileData>("cmi_is_jailed") {
    override val description = "Passes when the player is in jail."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    /**
     * Handles `CMIPlayerJailEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handleJail(event: CMIPlayerJailEvent) {
        val player = event.user?.player
        player?.run { toDispatcher().updateEffects() }
    }

    /**
     * Handles `CMIPlayerUnjailEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    fun handleUnjail(event: CMIPlayerUnjailEvent) {
        val player = event.user?.player
        player?.run { toDispatcher().updateEffects() }
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false

        return user.isJailed
    }
}
