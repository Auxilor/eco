package wiki.ecohub.core.extension

/**
 * Thrown when an extension jar has a missing or malformed manifest.
 *
 * @param message What is wrong with the extension.
 */
class InvalidExtensionException(message: String) : Exception(message)
