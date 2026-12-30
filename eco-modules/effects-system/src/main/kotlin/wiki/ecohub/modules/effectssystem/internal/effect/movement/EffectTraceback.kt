package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val TICKS_PER_SECOND = 20L

/**
 * Teleports the player back to where they were a specified number of seconds ago.
 *
 * Reads `seconds`.
 */
object EffectTraceback : Effect<NoCompileData>("traceback") {
    override val description = "Teleports the player back to where they were a specified number of seconds ago."
    override val categories = setOf("movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "seconds",
            message = "You must specify the amount of seconds to go back in time (1-30)!",
            description = "How many seconds into the past to teleport the player (clamped to 1–30). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% / 10"
        )
    }

    private const val key = "libreforge_traceback"

    /**
     * Implementation notes:
     * - `val index = times.size - time`: Most recent is last
     */
    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val time = config.getDoubleFromExpression("seconds", data).toInt().coerceIn(1..30)

        @Suppress("UNCHECKED_CAST")
        val times = (player.getPluginMetadata(key) as? List<Location>).orEmpty()

        val index = times.size - time

        val location = times.getOrElse(index) { times.lastOrNull() } ?: return false

        player.teleportRegionAware(location)

        return true
    }

    override fun postRegister() {
        plugin.scheduler.global().runTimer(TICKS_PER_SECOND, TICKS_PER_SECOND) {
            for (player in Bukkit.getServer().onlinePlayers) {
                player.runOwned {
                    recordLocation(player)
                }
            }
        }
    }

    private fun recordLocation(player: Player) {
        if (!player.isOnline) {
            return
        }

        @Suppress("UNCHECKED_CAST")
        val times = (player.getPluginMetadata(key) as? List<Location>).orEmpty()
        val newTimes = (if (times.size < 30) times else times.drop(1)) + player.location

        player.removePluginMetadata(key)
        player.setPluginMetadata(key, newTimes)
    }
}
