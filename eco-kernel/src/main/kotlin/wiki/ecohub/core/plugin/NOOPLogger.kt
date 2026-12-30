package wiki.ecohub.core.plugin

import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * A logger that discards every record.
 */
object NOOPLogger : Logger("eco_noop", null as String?) {
    override fun log(record: LogRecord?) = Unit
}
