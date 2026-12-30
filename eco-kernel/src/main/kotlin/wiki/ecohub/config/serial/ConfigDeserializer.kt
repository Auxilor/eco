package wiki.ecohub.config.serial

import wiki.ecohub.config.Config

/**
 * Deserialize objects from configs.
 *
 * Deserializers should **never** throw errors due to invalid configs,
 * all edge cases must be covered, and all failures must be encapsulated as null.
 *
 * @param T The type of object to deserialize.
 */
fun interface ConfigDeserializer<T> {
    /**
     * Deserialize a config to an object.
     *
     * @param config The config.
     * @return The object, or null if invalid.
     */
    fun deserialize(config: Config): T?
}
