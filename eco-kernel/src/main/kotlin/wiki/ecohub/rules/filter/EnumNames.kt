package wiki.ecohub.rules.filter

import java.util.Locale

/**
 * Config strings matched against enum constant names, ignoring case, by set lookup. Immutable.
 */
class EnumNames(
    private val names: List<String>
) : List<String> by names {
    private val uppercase: Set<String> = names.mapTo(HashSet()) { it.uppercase(Locale.ROOT) }

    /**
     * If [name], an enum constant name or a key path, is in the list ignoring case.
     */
    fun hasName(name: String): Boolean =
        name.uppercase(Locale.ROOT) in uppercase
}
