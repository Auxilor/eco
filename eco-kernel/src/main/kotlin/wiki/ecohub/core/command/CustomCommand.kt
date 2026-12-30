package wiki.ecohub.core.command

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A command from commands.yml that runs effects on a player.
 *
 * The alias can hold static arguments, a `<player>` argument to run on another player, and a `<value>` or `[value]` argument passed to the effects as the trigger value. Reads `effects`.
 *
 * @property id The command ID.
 * @param alias The command and its arguments, separated by spaces.
 * @property permission The permission required, or null for none.
 * @param plugin The plugin.
 * @param config The command config.
 */
class CustomCommand(
    override val id: String,
    alias: String,
    val permission: String?,
    plugin: EcoPlugin,
    config: Config
) : KRegistrable {
    private val parts = alias.split(" ").filter { it.isNotBlank() }

    /**
     * The command name, lowercase.
     */
    val commandName = parts.first().lowercase()
    private val arguments = parts.drop(1)

    private val staticArguments = arguments
        .mapIndexedNotNull { index, arg ->
            if (!arg.startsWith("<") && !arg.startsWith("[")) index to arg else null
        }

    /**
     * The index of the `<player>` argument, or -1 if there is none.
     */
    val playerArgIndex = arguments.indexOfFirst { it.equals("<player>", ignoreCase = true) }

    /**
     * The index of the `<value>` argument, or -1 if there is none.
     */
    val requiredValueArgIndex = arguments.indexOfFirst { it.equals("<value>", ignoreCase = true) }
    /**
     * The index of the `[value]` argument, or -1 if there is none.
     */
    val optionalValueArgIndex = arguments.indexOfFirst { it.equals("[value]", ignoreCase = true) }
    /**
     * The index of the value argument, required or optional, or -1 if there is none.
     */
    val valueArgIndex = when {
        requiredValueArgIndex != -1 -> requiredValueArgIndex
        optionalValueArgIndex != -1 -> optionalValueArgIndex
        else -> -1
    }

    /**
     * If the command takes a player argument.
     */
    val hasPlayerArg = playerArgIndex != -1
    /**
     * If the command takes a value argument.
     */
    val hasValueArg = valueArgIndex != -1
    /**
     * If the value argument is required.
     */
    val hasRequiredValueArg = requiredValueArgIndex != -1

    /**
     * The effects run by the command.
     */
    val commandEffects = Effects.compileChain(
        config.getSubsections("effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "Command $id effects")
    )

    /**
     * The built command, a players only command unless it takes a player argument.
     */
    val command = if (hasPlayerArg) {
        plugin.command(commandName, permission) {
            executes { if (matchesStaticArguments()) trigger(player(playerArgIndex)) }
            completes { completions() }
        }
    } else {
        plugin.playerCommand(commandName, permission) {
            executes { if (matchesStaticArguments()) trigger(sender) }
            completes { completions() }
        }
    }

    private fun CommandContext<*>.matchesStaticArguments() =
        staticArguments.all { (index, expected) -> args.getOrNull(index).equals(expected, ignoreCase = true) }

    private fun CommandContext<*>.trigger(player: Player) {
        val amount = args.getOrNull(valueArgIndex)?.let { it.toDoubleOrNull() ?: fail("invalid-amount") }
            ?: if (hasRequiredValueArg) fail("must-specify-amount") else 1.0

        player.runOwned {
            commandEffects?.trigger(
                player.toDispatcher(),
                TriggerData(
                    player = player,
                    value = amount
                )
            )
        }
    }

    private fun CommandContext<*>.completions(): List<String> {
        val argIndex = args.size - 1
        val staticArgument = staticArguments.find { (index, _) -> index == argIndex }

        return when {
            staticArgument != null -> listOf(staticArgument.second)
            hasPlayerArg && argIndex == playerArgIndex -> playerNames()
            hasValueArg && argIndex == valueArgIndex -> listOf("1", "5", "10", "100", "1000")
            else -> emptyList()
        }
    }

    override fun onRegister() {
        command.register()
    }

    override fun onRemove() {
        command.unregister()
    }
}
