package wiki.ecohub.core.extension

import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * Logs through the owning plugin's logger, tagging each message with the extension's ID.
 *
 * Records are handed to the plugin's logger rather than its handlers, so the plugin's own
 * prefix and level still apply.
 *
 * Its parent is the plugin logger, so it inherits that level rather than defaulting to INFO.
 *
 * @param pluginLogger The owning plugin's logger.
 * @param id           The extension's ID.
 */
internal class ExtensionLogger(
    private val pluginLogger: Logger,
    id: String
) : Logger("${pluginLogger.name}.$id", null) {
    private val prefix = "[$id] "

    init {
        parent = pluginLogger
    }

    override fun log(record: LogRecord) {
        record.message = prefix + record.message.orEmpty()
        pluginLogger.log(record)
    }
}
