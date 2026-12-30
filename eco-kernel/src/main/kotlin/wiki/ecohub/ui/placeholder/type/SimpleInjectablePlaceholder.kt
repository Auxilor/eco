package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.PatternUtils
import java.util.Objects
import java.util.regex.Pattern

/**
 * A template class for simple injectable placeholders, matched against a literal identifier.
 *
 * Create a new simple injectable placeholder.
 *
 * @param identifier The identifier.
 */
abstract class SimpleInjectablePlaceholder protected constructor(
    /**
     * The identifier of the placeholder.
     */
    private val identifier: String
) : InjectablePlaceholder {
    /**
     * The placeholder pattern.
     */
    private val pattern: Pattern = PatternUtils.compileLiteral(identifier)

    /**
     * The identifier wrapped in percent signs, e.g. "%identifier%".
     */
    private val wrappedIdentifier: String = "%$identifier%"

    override fun tryTranslateQuickly(
        text: String,
        context: PlaceholderContext
    ): String {
        return text.replace(
            oldValue = this.wrappedIdentifier,
            newValue = this.getValue(this.identifier, context).orEmpty()
        )
    }

    override fun getPattern(): Pattern = pattern

    override fun toString(): String {
        return "SimpleInjectablePlaceholder{" +
                "identifier='" + identifier + '\'' +
                '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is SimpleInjectablePlaceholder) {
            return false
        }

        return identifier == other.identifier
    }

    override fun hashCode(): Int = Objects.hash(identifier)
}
