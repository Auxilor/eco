package wiki.ecohub.ui.text

import org.bukkit.entity.Player
import wiki.ecohub.rules.filter.EnumNames
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * Get if this iterable contains an element, ignoring case.
 *
 * @param element The element to look for.
 * @return If an element equal to it, ignoring case, is contained.
 */
fun Iterable<String>.containsIgnoreCase(element: String): Boolean =
    any { it.equals(element, ignoreCase = true) }

/**
 * If [name], an enum constant name, is in this list ignoring case.
 */
fun Collection<String>.hasEnumName(name: String): Boolean =
    (this as? EnumNames)?.hasName(name) ?: this.any { it.equals(name, ignoreCase = true) }

/**
 * Format each string in this list for display, translating colour codes and, optionally,
 * placeholders.
 *
 * Each element is formatted individually, exactly as by [String.formatEco], which lists the
 * placeholder and colour code formats processed. Note that [formatPlaceholders] defaults to
 * false, so by default no placeholders are translated and [player] has no effect.
 *
 * @param player             The player to translate placeholders with respect to.
 * @param formatPlaceholders If placeholders should be translated as well as colour codes.
 * @return A new list of formatted strings, in the same order.
 * @see StringUtils.formatList
 */
fun List<String>.formatEco(
    player: Player? = null,
    formatPlaceholders: Boolean = false
): List<String> = StringUtils.formatList(
    this,
    player,
    if (formatPlaceholders) StringUtils.FormatOption.WITH_PLACEHOLDERS else StringUtils.FormatOption.WITHOUT_PLACEHOLDERS
)

/**
 * Format each string in this list for display, translating `%placeholder%` placeholders
 * against a context and then translating colour codes.
 *
 * Placeholders are always translated by this overload. Each element is formatted individually,
 * exactly as by [String.formatEco], which lists the colour code formats processed.
 *
 * @param context The context to translate placeholders with respect to.
 * @return A new list of formatted strings, in the same order.
 * @see StringUtils.formatList
 */
fun List<String>.formatEco(
    context: PlaceholderContext
): List<String> = StringUtils.formatList(
    this,
    context
)

/**
 * Wrap each string in this list into lines of roughly a given width, preserving colours and
 * decorations across the line break.
 *
 * Each element is wrapped individually, exactly as by [String.lineWrap], and the resulting
 * lines are flattened into a single list in order.
 *
 * @param width          The target length of each line, in characters.
 * @param preserveMargin If each element's leading whitespace margin should be re-applied to the
 *                       start of every line after its first.
 * @return The wrapped lines, as legacy strings.
 * @see StringUtils.lineWrap
 */
fun List<String>.lineWrap(width: Int, preserveMargin: Boolean = true): List<String> =
    StringUtils.lineWrap(this, width, preserveMargin)

/**
 * Get the last value of `key:value` arguments that parses, ignoring any after the second `:`.
 *
 * @param V The type of the parsed value.
 * @param key   The key.
 * @param parse The value parser, returning null for an invalid value.
 * @return The value, or null if no argument parses.
 */
fun <V : Any> Array<out String>.lastParsed(key: String, parse: (String) -> V?): V? =
    mapNotNull { arg ->
        val argSplit = arg.split(":")
        if (argSplit[0].equals(key, true) && argSplit.size >= 2) parse(argSplit[1]) else null
    }.lastOrNull()
