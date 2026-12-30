package wiki.ecohub.core.plugin.startup

/**
 * An error thrown when eco is outdated.
 *
 * @param message The message.
 */
open class OutdatedEcoVersionError(message: String) : Error(message)
