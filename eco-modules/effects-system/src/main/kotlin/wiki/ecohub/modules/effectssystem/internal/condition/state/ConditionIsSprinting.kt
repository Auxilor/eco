package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerToggleSprintEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the player is sprinting.
 *
 * Registered as the `is_sprinting` condition.
 */
object ConditionIsSprinting : Condition<NoCompileData>("is_sprinting") {
    override val description = "Passes when the player is sprinting."
    override val categories = setOf("player")
    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.isSprinting
    }

    /**
     * Re-evaluates the affected entity's effects when [PlayerToggleSprintEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerToggleSprintEvent) {
        event.player.toDispatcher().updateEffects()
    }
}
