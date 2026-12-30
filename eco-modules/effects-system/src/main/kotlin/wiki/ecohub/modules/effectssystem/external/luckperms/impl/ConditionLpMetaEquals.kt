package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpMetaData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the LuckPerms meta value of the player matches.
 *
 * Registered as the `lp_meta_equals` condition. Reads `key` and `value`.
 */
object ConditionLpMetaEquals : Condition<NoCompileData>("lp_meta_equals") {
    override val description = "Passes when the LuckPerms meta value of the player matches."
    override val categories = setOf("permission")
    override val additionalInfo = listOf("Requires the LuckPerms plugin.")

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the meta key!",
            description = "The LuckPerms meta key to read.",
            type = ArgType.STRING,
            example = "rank-color"
        )
        require(
            name = "value",
            message = "You must specify the meta value!",
            description = "The value the meta must have.",
            type = ArgType.STRING,
            example = "gold"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val metaData = player.lpMetaData ?: return false
        val value = metaData.getMetaValue(config.getString("key")) ?: return false

        return value.equals(config.getString("value"), ignoreCase = true)
    }
}
