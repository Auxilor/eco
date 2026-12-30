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
 * Passes when the numeric LuckPerms meta value is at or below the maximum.
 *
 * Registered as the `lp_meta_below` condition. Reads `key` and `value`.
 */
object ConditionLpMetaBelow : Condition<NoCompileData>("lp_meta_below") {
    override val description = "Passes when the numeric LuckPerms meta value is at or below the maximum."
    override val categories = setOf("permission")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Fails if the meta key is not set or is not a number."
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the meta key!",
            description = "The LuckPerms meta key to read.",
            type = ArgType.STRING,
            example = "mine-tier"
        )
        require(
            name = "value",
            message = "You must specify the maximum value!",
            description = "The maximum value the meta must have.",
            type = ArgType.EXPRESSION,
            example = "5"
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
        val meta = metaData.getMetaValue(config.getString("key"))?.toDoubleOrNull() ?: return false

        return meta <= config.getDoubleFromExpression("value", player)
    }
}
