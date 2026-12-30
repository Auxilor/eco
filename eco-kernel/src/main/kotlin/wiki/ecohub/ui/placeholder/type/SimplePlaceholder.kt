package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.text.PatternUtils
import java.util.Objects
import java.util.regex.Pattern

/**
 * A template class for simple registrable placeholders, matched against a literal identifier.
 *
 * Create a new simple placeholder.
 *
 * @param plugin     The plugin.
 * @param identifier The identifier.
 */
abstract class SimplePlaceholder protected constructor(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    /**
     * The identifier of the placeholder.
     */
    private val identifier: String
) : RegistrablePlaceholder {
    /**
     * The placeholder pattern.
     */
    private val pattern: Pattern = PatternUtils.compileLiteral(identifier)

    override fun tryTranslateQuickly(
        text: String,
        context: PlaceholderContext
    ): String {
        return text.replace(
            oldValue = "%" + this.identifier + "%",
            newValue = this.getValue(this.identifier, context).orEmpty()
        )
    }

    override fun getPattern(): Pattern = pattern

    override fun getPlugin(): EcoPlugin = plugin

    override fun toString(): String {
        return "SimplePlaceholder{" +
                "plugin='" + plugin + '\'' +
                "identifier='" + identifier + '\'' +
                '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is SimplePlaceholder) {
            return false
        }

        return pattern == other.getPattern()
                && plugin == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(identifier, plugin)
}
