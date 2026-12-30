package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpMetaData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the value to a numeric LuckPerms meta value of the player.
 *
 * Registered as the `lp_value_to_meta` mutator. Reads `key`.
 */
object MutatorLpValueToMeta : Mutator<NoCompileData>("lp_value_to_meta") {
    override val description = "Sets the value to a numeric LuckPerms meta value of the player."

    override val categories = setOf("value", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "No-ops if the meta key is not set or is not a number."
    )

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the meta key!",
            description = "The LuckPerms meta key to read.",
            type = ArgType.STRING,
            example = "mine-tier"
        )
    }

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VALUE)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val meta = data.player?.lpMetaData?.getMetaValue(config.getString("key"))?.toDoubleOrNull() ?: return data

        return data.copy(
            value = meta
        )
    }
}
