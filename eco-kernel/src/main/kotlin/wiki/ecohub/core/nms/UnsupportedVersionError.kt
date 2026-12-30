package wiki.ecohub.core.nms


/**
 * Server running an unsupported version.
 *
 * Create a new unsupported version error, thrown if the server is running a version
 * that eco has no proxy implementation for.
 *
 * The message includes [ProxyConstants.NMS_VERSION].
 */
open class UnsupportedVersionError : Error("You're running an unsupported server version: " + ProxyConstants.NMS_VERSION)
