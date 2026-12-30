package wiki.ecohub.config.serial

import wiki.ecohub.config.Config

/**
 * Serialize objects to configs.
 *
 * @param T The type of object to serialize.
 */
fun interface ConfigSerializer<T> {
    /**
     * Serialize an object to a config.
     *
     * @param obj The object.
     * @return The config.
     */
    fun serialize(obj: T): Config
}
