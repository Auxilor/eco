package wiki.ecohub.commands

import wiki.ecohub.core.command.EcoSubcommands
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin

/** The `/ecocore` command and its subcommands. */
internal fun EcoPlugin.ecoCommand() = command(name = "ecocore", permission = "eco.command.ecocore") {
    reloadCommand()
    pointsCommand()
    triggerCommand()
    debugCommand()
    getItemDataCommand()
    EcoSubcommands.applyTo(this)
}
