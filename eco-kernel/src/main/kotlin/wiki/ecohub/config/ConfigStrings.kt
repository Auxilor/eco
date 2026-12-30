package wiki.ecohub.config

import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import wiki.ecohub.ui.text.StringUtils

/**
 * Reads strings from a config.
 */
interface ConfigStrings : PlaceholderInjectable {
    /**
     * Get a formatted string from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or an empty string if not found.
     */
    fun getFormattedString(path: String): String = getString(path, true, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a formatted string from config.
     *
     * @param path   The key to fetch the value from.
     * @param option The format option.
     * @return The found value, or an empty string if not found.
     */
    fun getFormattedString(
        path: String,
        option: StringUtils.FormatOption
    ): String = getString(path, true, option)

    /**
     * Get a formatted string from config.
     *
     * @param path    The key to fetch the value from.
     * @param context The placeholder context.
     * @return The found value, or an empty string if not found.
     */
    fun getFormattedString(
        path: String,
        context: PlaceholderContext
    ): String = getFormattedStringOrNull(path, context).orEmpty()

    /**
     * Get a string from config.
     *
     * Not formatted.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or an empty string if not found.
     */
    fun getString(path: String): String = getString(path, false, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)

    /**
     * Get a string from config.
     *
     * @param path   The key to fetch the value from.
     * @param format If the string should be formatted.
     * @param option The format option.
     * @return The found value, or an empty string if not found.
     */
    fun getString(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): String = getStringOrNull(path, format, option).orEmpty()

    /**
     * Get a formatted string from config.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getFormattedStringOrNull(path: String): String? = getStringOrNull(path, true, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a formatted string from config.
     *
     * @param path   The key to fetch the value from.
     * @param option The format option.
     * @return The found value, or null if not found.
     */
    fun getFormattedStringOrNull(
        path: String,
        option: StringUtils.FormatOption
    ): String? = getStringOrNull(path, true, option)

    /**
     * Get a formatted string from config.
     *
     * @param path    The key to fetch the value from.
     * @param context The placeholder context.
     * @return The found value, or null if not found.
     */
    fun getFormattedStringOrNull(
        path: String,
        context: PlaceholderContext
    ): String? {
        val nullable = getStringOrNull(path) ?: return null

        return StringUtils.format(nullable, context.withInjectableContext(this))
    }

    /**
     * Get a string from config.
     *
     * Not formatted.
     *
     * @param path The key to fetch the value from.
     * @return The found value, or null if not found.
     */
    fun getStringOrNull(path: String): String? = getStringOrNull(path, false, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a string from config.
     *
     * @param path   The key to fetch the value from.
     * @param format If the string should be formatted.
     * @param option The format option. If format is false, this will be ignored.
     * @return The found value, or null if not found.
     */
    fun getStringOrNull(
        path: String,
        format: Boolean,
        option: StringUtils.FormatOption
    ): String?
}
