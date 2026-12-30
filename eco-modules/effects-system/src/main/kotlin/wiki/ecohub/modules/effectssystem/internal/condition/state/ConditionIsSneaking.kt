package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerToggleSneakEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the player is sneaking.
 *
 * Registered as the `is_sneaking` condition.
 */
object ConditionIsSneaking : Condition<NoCompileData>("is_sneaking") {
    override val description = "Passes when the player is sneaking."
    override val categories = setOf("player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.isSneaking
    }

    /**
     * Re-evaluates the affected entity's effects when [PlayerToggleSneakEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerToggleSneakEvent) {
        event.player.toDispatcher().updateEffects()
    }
}
