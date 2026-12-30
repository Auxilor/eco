package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerExpChangeEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the player's XP level is below the specified level.
 *
 * Registered as the `below_xp_level` condition. Reads `level`.
 */
object ConditionBelowXPLevel : Condition<NoCompileData>("below_xp_level") {
    override val description = "Passes when the player's XP level is below the specified level."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "level",
            message = "You must specify the xp level!",
            description = "The XP level threshold; the player must be below this value.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.level < config.getIntFromExpression("level", player)
    }

    /**
     * Re-evaluates the affected entity's effects when [PlayerExpChangeEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerExpChangeEvent) {
        event.player.toDispatcher().updateEffects()
    }
}
