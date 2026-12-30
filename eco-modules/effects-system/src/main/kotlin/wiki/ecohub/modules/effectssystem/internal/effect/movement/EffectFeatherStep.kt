package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.Tag
import org.bukkit.event.EventHandler
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Prevents the player trampling crops.
 */
object EffectFeatherStep : Effect<NoCompileData>("feather_step") {
    override val description = "Prevents the player trampling crops."
    override val categories = setOf("movement", "player")

    private val players = ConcurrentHashMap<UUID, MutableList<UUID>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        players.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(identifiers.uuid)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        players[dispatcher.uuid]?.remove(identifiers.uuid)
    }

    /**
     * Implementation notes:
     * - `if (player.location.block.type in Tag.PRESSURE_PLATES.values`: Extra check for pressure plates
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerInteractEvent) {
        if (event.action != Action.PHYSICAL) {
            return
        }

        val player = event.player

        if (player.location.block.type in Tag.PRESSURE_PLATES.values
            || player.location.subtract(0.0, 1.0, 0.0).block.type in Tag.PRESSURE_PLATES.values
        ) {
            return
        }

        if (!players[player.uniqueId].isNullOrEmpty()) {
            event.isCancelled = true
        }
    }
}
