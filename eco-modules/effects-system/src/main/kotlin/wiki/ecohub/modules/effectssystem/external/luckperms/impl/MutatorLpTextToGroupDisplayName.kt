package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the text to the display name of a LuckPerms group.
 *
 * Registered as the `lp_text_to_group_display_name` mutator. Reads `group`.
 */
object MutatorLpTextToGroupDisplayName : Mutator<NoCompileData>("lp_text_to_group_display_name") {
    override val description = "Sets the text to the display name of a LuckPerms group."

    override val categories = setOf("chat", "permission")

    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "No-ops if the group is not loaded."
    )

    override val arguments = arguments {
        require(
            name = "group",
            message = "You must specify the group!",
            description = "The name of the LuckPerms group to read the display name from.",
            type = ArgType.STRING,
            example = "vip"
        )
    }

    override val parameterTransformers = parameterTransformers {
        adds(TriggerParameter.TEXT)
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val group = LuckPermsManager.luckPerms?.run { groupManager.getGroup(config.getString("group")) } ?: return data

        return data.copy(
            text = group.displayName ?: group.name
        )
    }
}
