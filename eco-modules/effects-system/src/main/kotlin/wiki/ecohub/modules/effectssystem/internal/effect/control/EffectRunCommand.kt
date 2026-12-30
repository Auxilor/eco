package wiki.ecohub.modules.effectssystem.internal.effect.control

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.platform.dispatchConsoleCommand
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.translatePlaceholders

/**
 * Runs one or more commands as the console when triggered.
 */
object EffectRunCommand : Effect<NoCompileData>("run_command") {
    override val description = "Runs one or more commands as the console when triggered."
    override val categories = setOf("chat")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            listOf("commands", "command"),
            "You must specify the command(s) to run!",
            description = "The command or list of commands to run as console. Use %player% and %victim% as placeholders.",
            type = ArgType.STRING_LIST,
            example = listOf("say %player% used an ability!", "effect give %player% speed 5 1")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val victim = data.victim as? Player

        val commands = config.getStrings(pluralPath = "commands", singularPath = "command")
            .map { entry ->
                entry.replace(oldValue = "%player%", newValue = player?.name ?: "%player%")
                    .replace(oldValue = "%victim%", newValue = victim?.name.orEmpty())
            }
            .map { it.translatePlaceholders(config.toPlaceholderContext(data)) }
            .dropLastWhile { it.isEmpty() }

        Bukkit.getServer().runGlobal {
            commands.forEach { command ->
                Bukkit.getServer().dispatchConsoleCommand(command)
            }
        }

        return true
    }
}
