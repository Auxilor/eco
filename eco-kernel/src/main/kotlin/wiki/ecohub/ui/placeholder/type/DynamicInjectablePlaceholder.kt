package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import java.util.Objects
import java.util.regex.Pattern

/**
 * A template class for dynamic injectable placeholders, matched against a regex pattern.
 *
 * Create a new dynamic injectable placeholder.
 *
 * @param pattern The pattern.
 */
abstract class DynamicInjectablePlaceholder protected constructor(
    /**
     * The placeholder pattern.
     */
    private val pattern: Pattern
) : InjectablePlaceholder {
    override fun getPattern(): Pattern = pattern

    override fun toString(): String {
        return "DynamicInjectablePlaceholder{" +
                "pattern='" + pattern + '\'' +
                '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is DynamicInjectablePlaceholder) {
            return false
        }

        return pattern == other.getPattern()
    }

    override fun hashCode(): Int = Objects.hash(pattern)
}
