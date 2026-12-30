package wiki.ecohub.modules.effectssystem.internal.effect.player.inventory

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
 * Prevents the player from dropping their inventory on death.
 */
object EffectKeepInventory : Effect<NoCompileData>("keep_inventory") {
    override val description = "Prevents the player from dropping their inventory on death."
    override val categories = setOf("player", "inventory")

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
     * Keeps the player's inventory on death and clears the drops.
     *
     * @param event The death event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerDeathEvent) {
        val player = event.entity

        if (!players[player.uniqueId].isNullOrEmpty()) {
            event.keepInventory = true
            event.drops.clear()
        }
    }
}
