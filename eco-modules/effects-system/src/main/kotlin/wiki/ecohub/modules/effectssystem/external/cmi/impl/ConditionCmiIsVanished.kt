package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import com.Zrips.CMI.events.CMIPlayerUnVanishEvent
import com.Zrips.CMI.events.CMIPlayerVanishEvent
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
 * Passes when the player is vanished.
 *
 * Registered as the `cmi_is_vanished` condition.
 */
object ConditionCmiIsVanished : Condition<NoCompileData>("cmi_is_vanished") {
    override val description = "Passes when the player is vanished."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin."
    )

    /**
     * Handles `CMIPlayerVanishEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handleVanish(event: CMIPlayerVanishEvent) {
        event.player?.run { toDispatcher().updateEffects() }
    }

    /**
     * Handles `CMIPlayerUnVanishEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handleUnVanish(event: CMIPlayerUnVanishEvent) {
        event.player?.run { toDispatcher().updateEffects() }
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false

        return user.isVanished
    }
}
