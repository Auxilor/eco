package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.lpQueryOptions
import wiki.ecohub.modules.effectssystem.external.luckperms.lpUser
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the value to the number of LuckPerms groups the player is in.
 *
 * Registered as the `lp_value_to_group_count` mutator.
 */
object MutatorLpValueToGroupCount : Mutator<NoCompileData>("lp_value_to_group_count") {
    override val description = "Sets the value to the number of LuckPerms groups the player is in."

    override val categories = setOf("value", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "Counts inherited groups.",
        "No-ops if the LuckPerms data of the player is not loaded."
    )

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.VALUE)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val player = data.player ?: return data
        val user = player.lpUser ?: return data

        return data.copy(
            value = user.getInheritedGroups(player.lpQueryOptions).size.toDouble()
        )
    }
}
