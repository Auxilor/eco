package wiki.ecohub.commands

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.text.StringUtils

/** `/ecocore reload`: reloads eco and reports how long it took. */
internal fun CommandBuilder<CommandSender>.reloadCommand() = subcommand(name = "reload", permission = "eco.command.reload") {
    executes {
        Bukkit.getServer().runGlobal {
            sender.sendMessage(
                plugin.langYml.getMessage("reloaded", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                    .replace(oldValue = "%time%", newValue = plugin.reloadWithTime(false).toNiceString())
            )
        }
    }
}
