@file:Suppress("UNCHECKED_CAST")

package wiki.ecohub.core.stdlib

import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.game.lookup.Testable
import wiki.ecohub.ui.text.StringUtils

/**
 * The message of the `@Deprecated` annotation on this object's class, or null if it is not deprecated.
 */
val Any.deprecationMessage: String?
    get() {
        val annotation = this::class.java.getAnnotation(Deprecated::class.java)
        return annotation?.message
    }

/** This value with maps turned into config sections of [type], also inside lists. */
/**
 * Should prevent !!float from being written.
 */
internal fun Any?.constrainConfigTypes(type: ConfigType): Any? = when (this) {
    is Map<*, *> -> {
        EcoConfigSection(type, this.normalizeToConfig(type))
    }

    is Iterable<*> -> {
        when (this.firstOrNull()) {
            null -> mutableListOf<Any>()
            is Map<*, *> -> (this as Iterable<Map<*, *>>).map { map -> EcoConfigSection(type, map.normalizeToConfig(type)) }
            else -> this.toMutableList()
        }
    }

    is Float -> {
        this.toDouble()
    }

    else -> {
        this
    }
}

/** @see Testable.matches */
fun <T> T?.matches(test: Testable<T>) =
    test.matches(this)

/**
 * Convert this object to a display string, formatting numbers and collections more nicely
 * than `toString` would.
 *
 * Null becomes `"null"`, doubles are rendered to two decimal places and drop the decimals
 * entirely when they are zero, and collections are rendered by converting each element the
 * same way and joining them with `", "`. Anything else falls back to its string value.
 *
 * @return The string representation.
 * @see StringUtils.toNiceString
 */
fun Any?.toNiceString(): String =
    StringUtils.toNiceString(this)
