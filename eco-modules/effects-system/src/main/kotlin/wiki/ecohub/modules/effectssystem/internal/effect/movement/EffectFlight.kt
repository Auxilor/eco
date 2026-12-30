package wiki.ecohub.modules.effectssystem.internal.effect.movement

import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Grants the player the ability to fly while the holder is active.
 */
object EffectFlight : Effect<NoCompileData>("flight") {
    override val description = "Grants the player the ability to fly while the holder is active."
    override val categories = setOf("movement", "player")

    override val shouldReload = false

    private val players = ConcurrentHashMap<UUID, MutableList<UUID>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return

        players.getOrPut(player.uniqueId) { CopyOnWriteArrayList() }.add(identifiers.uuid)
        player.allowFlight = !players[player.uniqueId].isNullOrEmpty()
    }

    override fun isApplied(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder): Boolean {
        val player = dispatcher.get<Player>() ?: return true
        return player.allowFlight
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        players[player.uniqueId]?.remove(identifiers.uuid)

        if (player.gameMode == GameMode.CREATIVE || player.gameMode == GameMode.SPECTATOR) {
            return
        }

        player.allowFlight = !players[player.uniqueId].isNullOrEmpty()
    }
}
