package wiki.ecohub.config.serial

import org.bukkit.Keyed

/**
 * Deserializer with a key.
 *
 * @param T The type of object to deserialize.
 * @see ConfigDeserializer
 */
interface KeyedDeserializer<T> : ConfigDeserializer<T>, Keyed
