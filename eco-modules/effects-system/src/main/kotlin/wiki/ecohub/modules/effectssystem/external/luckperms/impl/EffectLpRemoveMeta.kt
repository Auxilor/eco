package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import net.luckperms.api.node.NodeType
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.dataFor
import wiki.ecohub.modules.effectssystem.external.luckperms.modifyUser
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a LuckPerms meta key from the player.
 *
 * Registered as the `lp_remove_meta` effect. Reads `key` and `transient`.
 */
object EffectLpRemoveMeta : Effect<NoCompileData>("lp_remove_meta") {
    override val description = "Removes a LuckPerms meta key from the player."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Saves asynchronously, so the change is not visible immediately.",
        "Removes the meta in every context it was set in."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the meta key!",
            description = "The LuckPerms meta key to remove.",
            type = ArgType.STRING,
            example = "rank-color"
        )
        optional(
            "transient",
            description = "If the meta should be removed from transient data instead of normal data.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val key = config.getString("key")

        return modifyUser(player) { user ->
            user.dataFor(config).clear { node ->
                NodeType.META.tryCast(node).map { it.metaKey.equals(key, ignoreCase = true) }.orElse(false)
            }
        }
    }
}
