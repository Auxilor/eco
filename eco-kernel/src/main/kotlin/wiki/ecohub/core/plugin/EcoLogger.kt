package wiki.ecohub.core.plugin

import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.ui.text.StringUtils
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * A plugin logger that sends info messages to the console formatted, with colour codes.
 *
 * Other levels go to the server logger. Paper's console shows the name of the logger, but Spigot's does not, so the
 * plugin's name is added to the message there.
 *
 * @param plugin The plugin.
 */
class EcoLogger(private val plugin: EcoPlugin) : Logger(plugin.name, null as String?) {
    override fun info(msg: String) {
        Bukkit.getConsoleSender().sendMessage("[${plugin.name}] ${StringUtils.format(msg, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)}")
    }

    override fun log(record: LogRecord) {
        if (!Prerequisite.HAS_PAPER.isMet) {
            record.message = "[${plugin.name}] ${record.message.orEmpty()}"
        }
        super.log(record)
    }

    init {
        parent = plugin.server.logger
        this.level = Level.ALL
    }
}
