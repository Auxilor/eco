package wiki.ecohub.core.nms

/**
 * Generic error with proxy loading.
 *
 * Create a new proxy error, thrown if there is an error getting a proxy.
 *
 * @param message The message to send.
 * @param cause   The cause.
 */
open class ProxyError(
    message: String,
    cause: Throwable
) : Error(message, cause)
