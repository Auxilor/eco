package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.cacheddata.CachedPermissionData
import net.luckperms.api.util.Tristate
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the permission resolves to the specified tristate value for the player.
 *
 * Registered as the `lp_permission_tristate` condition. Reads `permission` and `state`.
 */
object ConditionLpPermissionTristate : Condition<NoCompileData>("lp_permission_tristate") {
    override val description =
        "Passes when the permission resolves to the specified tristate value for the player."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Unlike has_permission, this can check for UNDEFINED, meaning the permission is neither set nor unset.",
        "Uses the active LuckPerms contexts of the player."
    )

    override val arguments = arguments {
        require(
            name = "permission",
            message = "You must specify the permission!",
            description = "The permission node to check.",
            type = ArgType.STRING,
            example = "myplugin.vip.access"
        )
        optional(
            "state",
            description = "The tristate value the permission must resolve to.",
            type = ArgType.STRING,
            default = "TRUE",
            enumClass = Tristate::class
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val permissionData = lpPermissionData(player) ?: return false

        val state = config.getStringOrNull("state")?.let {
            runCatching { Tristate.valueOf(it.uppercase()) }.getOrNull()
        } ?: Tristate.TRUE

        return permissionData.checkPermission(config.getString("permission")) == state
    }

    private fun lpPermissionData(player: Player): CachedPermissionData? =
        LuckPermsManager.playerAdapter?.getPermissionData(player)
}
