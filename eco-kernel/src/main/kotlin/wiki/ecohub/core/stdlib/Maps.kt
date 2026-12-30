@file:Suppress("UNCHECKED_CAST")

package wiki.ecohub.core.stdlib

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.Configs

/** @see Configs.fromMap */
@Suppress("UNCHECKED_CAST")
fun Map<String?, Any?>.toConfig() = Configs.fromMap(this as Map<String, Any?>)

/** @see Configs.fromMap */
@Suppress("UNCHECKED_CAST")
fun Map<String?, Any?>.toConfig(type: ConfigType) = Configs.fromMap(this as Map<String, Any?>, type)

/** This map with string keys and each value made fit for a config of [type]. */
internal fun Map<*, *>.normalizeToConfig(type: ConfigType): Map<String, Any?> {
    val building = mutableMapOf<String, Any?>()

    for ((unprocessedKey, value) in this.entries) {
        if (unprocessedKey == null || value == null) {
            continue
        }

        val key = unprocessedKey.toString()

        val constrained = value.constrainConfigTypes(type)

        building[key] = constrained
    }

    return building
}
