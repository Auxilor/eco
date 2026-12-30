package wiki.ecohub.modules.effectssystem.external.luckperms.impl

import wiki.ecohub.core.plugin
import net.luckperms.api.actionlog.Action
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.luckperms.LuckPermsManager
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import java.util.UUID
import java.util.logging.Level

/**
 * Submits an entry to the LuckPerms action log.
 *
 * Registered as the `lp_log_action` effect. Reads `description`.
 */
object EffectLpLogAction : Effect<NoCompileData>("lp_log_action") {
    override val description = "Submits an entry to the LuckPerms action log."
    override val categories = setOf("permission", "meta")
    override val additionalInfo = listOf(
        "Requires the LuckPerms plugin.",
        "The entry is attributed to the player if the trigger has one, and to the console otherwise."
    )

    override val isPermanent = false

    private val consoleUuid = UUID(0, 0)

    override val arguments = arguments {
        require(
            name = "description",
            message = "You must specify the description!",
            description = "The description of the action, supporting placeholders.",
            type = ArgType.STRING,
            example = "Won the event"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val actionLogger = LuckPermsManager.luckPerms?.actionLogger ?: return false
        val player = data.player

        val action = actionLogger.actionBuilder()
            .source(player?.uniqueId ?: consoleUuid)
            .sourceName(player?.name ?: "Console")
            .targetType(Action.Target.Type.USER)
            .target(player?.uniqueId ?: consoleUuid)
            .targetName(player?.name ?: "Console")
            .description(config.getFormattedString("description", data))
            .build()

        actionLogger.submit(action).exceptionally { e ->
            plugin.logger.log(Level.WARNING, "Failed to submit a LuckPerms log action", e)
            null
        }

        return true
    }
}
