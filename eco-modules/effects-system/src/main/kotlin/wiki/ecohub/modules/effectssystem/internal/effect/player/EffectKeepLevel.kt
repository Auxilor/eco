package wiki.ecohub.modules.effectssystem.internal.effect.player

import org.bukkit.event.EventHandler
import org.bukkit.event.entity.PlayerDeathEvent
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
 * Prevents the player from losing their XP levels on death.
 */
object EffectKeepLevel : Effect<NoCompileData>("keep_level") {
    override val description = "Prevents the player from losing their XP levels on death."
    override val categories = setOf("economy", "player")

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
     * Keeps the player's level on death and drops no XP.
     *
     * @param event The death event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerDeathEvent) {
        val player = event.entity

        if (!players[player.uniqueId].isNullOrEmpty()) {
            event.keepLevel = true
            event.droppedExp = 0
        }
    }
}
