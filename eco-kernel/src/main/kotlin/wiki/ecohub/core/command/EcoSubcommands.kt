package wiki.ecohub.core.command

import org.bukkit.command.CommandSender
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Subcommands of `/ecocore` added from outside eco, such as by modules.
 *
 * `/ecocore` is built when eco enables, so a contributor must be added before then; a module
 * adds its own in [wiki.ecohub.core.extension.Extension.handleLoad].
 */
object EcoSubcommands {
    private val contributors = CopyOnWriteArrayList<CommandBuilder<CommandSender>.() -> Unit>()

    /**
     * Add subcommands to `/ecocore`.
     *
     * @param contributor Adds the subcommands to the `/ecocore` builder.
     */
    @JvmStatic
    fun add(contributor: CommandBuilder<CommandSender>.() -> Unit) {
        contributors += contributor
    }

    /**
     * Apply every added contributor to the `/ecocore` builder.
     *
     * @param builder The `/ecocore` builder.
     */
    fun applyTo(builder: CommandBuilder<CommandSender>) {
        contributors.forEach { builder.it() }
    }
}
