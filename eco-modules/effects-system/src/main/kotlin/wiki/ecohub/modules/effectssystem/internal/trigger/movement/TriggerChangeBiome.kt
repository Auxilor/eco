package wiki.ecohub.modules.effectssystem.internal.trigger.movement

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.registry.keyOf
import wiki.ecohub.game.block.biomeName
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `change_biome`, which fires when the player moves into a different biome.
 */
object TriggerChangeBiome : Trigger("change_biome") {
    override val description = "Fires when the player moves into a different biome."

    override val categories = setOf("world", "movement")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The player's location.",
        TriggerParameter.TEXT to "The key of the new biome."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.TEXT
    )

    private val lastBiome = ConcurrentHashMap<UUID, String>()

    /**
     * Implementation notes:
     * - `if (previous == null)`: Don't fire on first seen biome, only on transitions
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerMoveEvent) {
        val player = event.player
        if (Platform.current.isPaper && !event.hasChangedBlock()) {
            return
        }
        val newBiomeName = event.to.block.biomeName ?: return
        val previous = lastBiome[player.uniqueId]
        if (previous == newBiomeName) {
            return
        }
        lastBiome[player.uniqueId] = newBiomeName
        if (previous == null) {
            return
        }
        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                text = fullKey(event.to.block, newBiomeName)
            )
        )
    }

    private fun fullKey(block: Block, biomeName: String): String {
        val key = keyOf(block.biome)
        return if (key.key == biomeName) key.toString() else biomeName
    }

    /**
     * Forgets the last biome of a player who leaves.
     *
     * @param event The event.
     */
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        lastBiome.remove(event.player.uniqueId)
    }
}
