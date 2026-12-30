@file:JvmName("PlaceholderExtensions")

package wiki.ecohub.ui.placeholder

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.regex.Pattern

/**
 * A placeholder represents a string that can hold a value.
 */
interface Placeholder {
    /**
     * Get the plugin that owns the placeholder.
     *
     * @return The plugin, or null if the placeholder is not owned by a plugin.
     */
    fun getPlugin(): EcoPlugin?

    /**
     * Get the value of the placeholder.
     *
     * @param args    The args, i.e. the text matched by [getPattern].
     * @param context The context to resolve the value in.
     * @return The value, or null if the placeholder could not be resolved.
     */
    fun getValue(
        args: String,
        context: PlaceholderContext
    ): String?

    /**
     * Get the pattern that this placeholder matches.
     *
     * @return The pattern.
     */
    fun getPattern(): Pattern

    /**
     * Get the pattern string.
     *
     * This method is available to allow for greater performance where the pattern string can be accessed without
     * compiling the regex.
     *
     * @return The pattern string.
     */
    fun getPatternString(): String = this.getPattern().pattern()

    /**
     * Get the pattern in a form fit to be shown to a user, e.g. in the list of placeholders that
     * PlaceholderAPI advertises.
     *
     * The default implementation returns the regex itself, which reads well enough for a
     * placeholder whose pattern is a literal. A placeholder matched by a pattern with quoting or
     * capturing groups in it should override this with a readable template, e.g.
     * `mining_top_<N>_name`.
     *
     * @return The display pattern.
     */
    fun getDisplayPattern(): String = this.getPatternString()

    /**
     * Try to translate all instances of this placeholder in text quickly.
     *
     * The default implementation performs no translation and returns the text unchanged; placeholders that can be
     * matched without running the regex should override this.
     *
     * @param text    The text to translate.
     * @param context The context to resolve the value in.
     * @return The translated text.
     */
    fun tryTranslateQuickly(
        text: String,
        context: PlaceholderContext
    ): String = text

    /**
     * Get the identifier for the placeholder.
     *
     * @return The identifier, which defaults to the pattern string.
     */
    @Deprecated("Some placeholders may not have an identifier. Use getPattern() instead.")
    fun getIdentifier(): String = this.getPattern().pattern()
}
