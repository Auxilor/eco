package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpMetaData
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the value to the LuckPerms weight of the player.
 *
 * Registered as the `lp_value_to_weight` mutator.
 */
object MutatorLpValueToWeight : Mutator<NoCompileData>("lp_value_to_weight") {
    override val description = "Sets the value to the LuckPerms weight of the player."

    override val categories = setOf("value", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "No-ops if the LuckPerms data of the player is not loaded."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VALUE)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val weight = data.player?.lpMetaData?.weight ?: return data

        return data.copy(
            value = weight.toDouble()
        )
    }
}
