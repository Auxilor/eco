package wiki.ecohub.data.pdc

import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataHolder
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.data.persistentDataTypeOf
import kotlin.reflect.KClass

/**
 * The value saved under [key], a namespaced key such as `eco:spider_climbing`, or null if there is
 * none or [key] is not a valid namespaced key.
 */
fun <T : Any> PersistentDataHolder.getPersistentData(key: String, type: KClass<T>): T? {
    val namespacedKey = NamespacedKey.fromString(key) ?: return null
    @Suppress("UNCHECKED_CAST")
    return persistentDataContainer.get(namespacedKey, persistentDataTypeOf(type) as PersistentDataType<*, T>)
}

/**
 * Save [value] under [key]; does nothing if [key] is not a valid namespaced key.
 */
fun <T : Any> PersistentDataHolder.setPersistentData(key: String, type: KClass<T>, value: T) {
    val namespacedKey = NamespacedKey.fromString(key) ?: return
    @Suppress("UNCHECKED_CAST")
    persistentDataContainer.set(namespacedKey, persistentDataTypeOf(type) as PersistentDataType<*, T>, value)
}

/**
 * Check whether anything is saved under [key]; false if [key] is not a valid namespaced key.
 *
 * @param key The namespaced key, as a string.
 * @return If data is present.
 */
fun PersistentDataHolder.hasPersistentData(key: String): Boolean {
    val namespacedKey = NamespacedKey.fromString(key) ?: return false
    return persistentDataContainer.has(namespacedKey)
}

/**
 * Remove anything saved under [key]; does nothing if [key] is not a valid namespaced key.
 *
 * @param key The namespaced key, as a string.
 */
fun PersistentDataHolder.removePersistentData(key: String) {
    val namespacedKey = NamespacedKey.fromString(key) ?: return
    persistentDataContainer.remove(namespacedKey)
}
