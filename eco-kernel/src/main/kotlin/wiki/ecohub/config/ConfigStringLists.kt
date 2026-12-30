package wiki.ecohub.config

import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import wiki.ecohub.ui.text.StringUtils

/**
 * Reads lists of strings from a config.
 */
interface ConfigStringLists : PlaceholderInjectable {
    /**
     * Get a list of strings from config.
     *
     * Formatted by default.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getFormattedStrings(path: String): List<String> = getStrings(path, true, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a list of strings from config.
     *
     * Formatted by default.
     *
     * @param path   The key to fetch the value from.
     * @param option The format option.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getFormattedStrings(
        path: String,
        option: StringUtils.FormatOption
    ): List<String> = getStrings(path, true, option)

    /**
     * Get a list of strings from config.
     *
     * Formatted.
     *
     * @param path    The key to fetch the value from.
     * @param context The placeholder context.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getFormattedStrings(
        path: String,
        context: PlaceholderContext
    ): List<String> = getFormattedStringsOrNull(path, context) ?: ArrayList()

    /**
     * Get a list of strings from config.
     *
     * Not formatted.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getStrings(path: String): List<String> = getStrings(path, false, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a list of strings from config.
     *
     * @param path   The key to fetch the value from.
     * @param format If the strings should be formatted.
     * @param option The option.
     * @return The found value, or a blank [ArrayList] if not found.
     */
    fun getStrings(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): List<String> = getStringsOrNull(path, format, option) ?: ArrayList()

    /**
     * Get a list of strings from config.
     *
     * Formatted.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getFormattedStringsOrNull(path: String): List<String>? = getStringsOrNull(path, true, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a list of strings from config.
     *
     * Formatted.
     *
     * @param path   The key to fetch the value from.
     * @param option The format option.
     * @return The found value, or null if not found.
     */
    fun getFormattedStringsOrNull(
        path: String,
        option: StringUtils.FormatOption
    ): List<String>? = getStringsOrNull(path, true, option)

    /**
     * Get a list of strings from config.
     *
     * Formatted.
     *
     * @param path    The key to fetch the value from.
     * @param context The placeholder context.
     * @return The found value, or null if not found.
     */
    fun getFormattedStringsOrNull(
        path: String,
        context: PlaceholderContext
    ): List<String>? {
        val nullable = getStringsOrNull(path) ?: return null

        return StringUtils.formatList(
            nullable,
            context.withInjectableContext(this)
        )
    }

    /**
     * Get a list of strings from config.
     *
     * Not formatted.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getStringsOrNull(path: String): List<String>? = getStringsOrNull(path, false, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a list of strings from config.
     *
     * @param path   The key to fetch the value from.
     * @param format If the strings should be formatted.
     * @param option The format option.
     * @return The found value, or null if not found.
     */
    fun getStringsOrNull(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): List<String>?
}
