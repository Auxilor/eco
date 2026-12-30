package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.model.user.User
import net.luckperms.api.node.types.PermissionNode
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.getContexts
import wiki.ecohub.modules.effectssystem.external.luckperms.modifyUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Grants a LuckPerms permission node to the player while the holder is active, removing it when the holder is disabled.
 *
 * Registered as the `lp_give_permission` effect. Reads `permission`, `value`, `contexts` and `transient`.
 */
object EffectLpGivePermission : Effect<NoCompileData>("lp_give_permission") {
    override val description =
        "Grants a LuckPerms permission node to the player while the holder is active, removing it when the holder is disabled."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Unlike give_permission, this supports LuckPerms contexts, so the permission can be limited to one server on a network.",
        "Saves asynchronously, so the change is not visible immediately."
    )

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to grant.",
            type = ArgType.STRING,
            example = "myplugin.vip.access"
        )
        optional(
            "value",
            description = "The value of the permission. Set to false to explicitly deny it.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "contexts",
            description = "The LuckPerms contexts to apply the permission in, as a list of key=value entries.",
            type = ArgType.STRING_LIST,
            default = "[]",
            example = listOf("server=survival")
        )
        optional(
            "transient",
            description = "If the permission should be added transiently, meaning it is never saved to storage.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    private val permissions = ConcurrentHashMap<UUID, MutableList<GivenPermission>>()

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

        val permission = GivenPermission(
            PermissionNode.builder(config.getString("permission"))
                .value(config.getBoolOrNull("value") != false)
                .context(config.getContexts("contexts"))
                .build(),
            config.getBoolOrNull("transient") != false,
            identifiers.uuid
        )

        permissions.getOrPut(dispatcher.uuid) { CopyOnWriteArrayList() }.add(permission)

        modifyUser(player) { user ->
            user.dataFor(permission).add(permission.node)
        }
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        val permission = permissions[dispatcher.uuid].orEmpty()
            .firstOrNull { it.uuid == identifiers.uuid }
            ?: return

        permissions[dispatcher.uuid]?.remove(permission)

        if (permissions[dispatcher.uuid].orEmpty().none { it.node == permission.node && it.transient == permission.transient }) {
            modifyUser(player) { user ->
                user.dataFor(permission).remove(permission.node)
            }
        }
    }

    private fun User.dataFor(permission: GivenPermission) =
        if (permission.transient) this.transientData() else this.data()

    private data class GivenPermission(
        val node: PermissionNode,
        val transient: Boolean,
        val uuid: UUID
    )
}
