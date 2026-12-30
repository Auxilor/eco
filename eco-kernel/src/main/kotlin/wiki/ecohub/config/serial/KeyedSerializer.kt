package wiki.ecohub.config.serial

import org.bukkit.Keyed

/**
 * Serializer with a key.
 *
 * @param T The type of object to serialize.
 * @see ConfigSerializer
 */
interface KeyedSerializer<T> : ConfigSerializer<T>, Keyed
