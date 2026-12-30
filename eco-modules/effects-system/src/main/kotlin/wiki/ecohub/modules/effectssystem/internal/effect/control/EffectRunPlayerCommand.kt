package wiki.ecohub.modules.effectssystem.internal.effect.control

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.platform.dispatchCommand
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.ui.text.translatePlaceholders

/**
 * Runs one or more commands as the player when triggered.
 *
 * Reads `as_op`.
 */
object EffectRunPlayerCommand : Effect<NoCompileData>("run_player_command") {
    override val description = "Runs one or more commands as the player when triggered."
    override val categories = setOf("chat")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            listOf("commands", "command"),
            "You must specify the command to run!",
            description = "The command or list of commands to run as the player. Use %player% and %victim% as placeholders.",
            type = ArgType.STRING_LIST,
            example = listOf("me does a flip!", "kill %victim%")
        )
        optional(
            "as_op",
            description = "Whether to temporarily grant the player operator permissions while running the commands.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val victim = data.victim as? Player

        val commands = config.getStrings(pluralPath = "commands", singularPath = "command")
            .map { entry -> entry.replace(oldValue = "%player%", newValue = player.name)
                .replace(oldValue = "%victim%", newValue = victim?.name.orEmpty())}
            .map { it.translatePlaceholders(config.toPlaceholderContext(data)) }
            .dropLastWhile { it.isEmpty() }

        val asOp = config.getBool("as_op")

        player.runOwned {
            val isOp = player.isOp

            commands.forEach { command ->
                try {
                    if (!isOp) {
                        player.isOp = asOp
                    }
                    player.dispatchCommand(command)
                } finally {
                    player.isOp = isOp
                }
            }
        }

        return true
    }
}
