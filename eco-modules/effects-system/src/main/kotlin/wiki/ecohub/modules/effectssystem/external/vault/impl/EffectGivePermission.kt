package wiki.ecohub.modules.effectssystem.external.vault.impl

import net.milkbowl.vault.permission.Permission
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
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
 * Effect `give_permission`.
 *
 * Grants a Vault permission node to the player while the holder is active, removing it when the holder is disabled.
 * Reads `permission`.
 *
 * @param handler The Vault permission handler.
 */
class EffectGivePermission(
    private val handler: Permission
) : Effect<NoCompileData>("give_permission") {
    override val description = "Grants a Vault permission node to the player while the holder is active, removing it when the holder is disabled."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to grant the player.",
            type = ArgType.STRING
        )
    }

    private val permissions = ConcurrentHashMap<UUID, MutableList<GivenPermission>>()

    /**
     * Implementation notes:
     * - `if (player.uniqueId.version() == 2)`: UUID Version 2 = NPC
     */
    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return

        if (player.uniqueId.version() == 2) {
            return
        }

        val permission = config.getString("permission")

        permissions.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(GivenPermission(permission, identifiers.uuid))
        handler.playerAdd(player, permission)
    }

    /**
     * Implementation notes:
     * - `if (permissions[dispatcher.uuid].orEmpty().none { it.permission == per...`: Remove the permission only if no other effect is giving it
     * - `if (player.uniqueId.version() == 2)`: UUID Version 2 = NPC
     */
    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        val permission = permissions[dispatcher.uuid].orEmpty()
            .firstOrNull { it.uuid == identifiers.uuid }
            ?: return

        permissions[dispatcher.uuid]?.remove(permission)

        if (permissions[dispatcher.uuid].orEmpty().none { it.permission == permission.permission }) {
            if (player.uniqueId.version() == 2) {
                return
            }

            handler.playerRemove(player, permission.permission)
        }
    }

    private data class GivenPermission(
        val permission: String,
        val uuid: UUID
    )
}
