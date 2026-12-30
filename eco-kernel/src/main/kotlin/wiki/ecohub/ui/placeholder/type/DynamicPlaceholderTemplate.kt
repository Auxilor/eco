package wiki.ecohub.ui.placeholder.type

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import java.util.Objects
import java.util.regex.Pattern

/**
 * A template class for dynamic registrable placeholders, matched against a regex pattern.
 *
 * Create a new dynamic placeholder.
 *
 * @param plugin  The plugin.
 * @param pattern The pattern.
 */
abstract class DynamicPlaceholderTemplate protected constructor(
    /**
     * The plugin that owns the placeholder.
     */
    private val plugin: EcoPlugin,
    /**
     * The placeholder pattern.
     */
    private val pattern: Pattern
) : RegistrablePlaceholder {
    override fun getPattern(): Pattern = pattern

    override fun getPlugin(): EcoPlugin = plugin

    override fun toString(): String {
        return "DynamicPlaceholderTemplate{" +
                "plugin='" + plugin + '\'' +
                "pattern='" + pattern + '\'' +
                '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        if (other !is DynamicPlaceholderTemplate) {
            return false
        }

        return pattern == other.getPattern()
                && plugin == other.getPlugin()
    }

    override fun hashCode(): Int = Objects.hash(pattern, plugin)
}
