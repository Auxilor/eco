package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.text.PatternUtils
import wiki.ecohub.ui.text.StringUtils
import java.util.Objects
import java.util.function.Supplier
import java.util.regex.Pattern

/**
 * A placeholder that cannot be registered, and exists purely in injection.
 *
 * Create a new static placeholder.
 *
 * @param identifier The identifier.
 * @param function   The function to retrieve the value.
 */
class StaticPlaceholder(
    identifier: String,
    /**
     * The function to retrieve the value of the placeholder.
     */
    private val function: Supplier<String?>
) : InjectablePlaceholder {
    /**
     * The identifier, wrapped in percent signs, e.g. "%identifier%".
     */
    private val identifier: String = "%$identifier%"

    /**
     * The raw identifier, used to lazily compile the pattern.
     */
    private val rawIdentifier: String = identifier

    /**
     * The placeholder pattern, lazily initialized from the raw identifier.
     */
    @Volatile
    private var pattern: Pattern? = null

    override fun getValue(
        args: String,
        context: PlaceholderContext
    ): String? = function.get()

    /**
     * Get the value of the placeholder.
     *
     * @return The value, or an empty string if the supplier returned null.
     */
    @Deprecated("Use getValue(String, PlaceholderContext) instead.")
    fun getValue(): String = function.get().orEmpty()

    override fun tryTranslateQuickly(
        text: String,
        context: PlaceholderContext
    ): String {
        return StringUtils.replaceQuickly(
            input = text,
            target = this.identifier,
            replacement = this.getValue(this.identifier, context).orEmpty()
        )
    }

    override fun getPattern(): Pattern {
        this.pattern?.let { return it }

        return synchronized(this) {
            this.pattern ?: PatternUtils.compileLiteral(this.rawIdentifier).also { this.pattern = it }
        }
    }

    override fun getPatternString(): String = this.rawIdentifier

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is StaticPlaceholder) {
            return false
        }
        return this.getPattern() == other.getPattern()
    }

    override fun hashCode(): Int = Objects.hash(this.getPatternString())
}
