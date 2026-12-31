package wiki.ecohub.ui.text

import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderManager
import kotlin.math.pow

private const val DECIMAL_BASE = 10
private const val MIN_MULTIPLIER = 0.01f

/**
 * Parse this string as a plain decimal number, faster than `toDoubleOrNull`.
 *
 * Only digits, one decimal point and a leading minus sign are accepted; exponents are not.
 *
 * @return The number, or null if the string is not one.
 */
fun String.fastToDoubleOrNull(): Double? {
    val len = length
    if (none { it in '0'..'9' }) return null

    var idx = 0
    val isNegative = this[0] == '-'
    if (isNegative) idx++

    var integerPart = 0.0
    var decimalPart = 0.0
    var decimalIdx = -1

    while (idx < len) {
        when (val char = this[idx]) {
            '.' -> {
                if (decimalIdx != -1) return null
                decimalIdx = idx
            }

            in '0'..'9' -> {
                val number = (char.code - '0'.code).toDouble()
                if (decimalIdx != -1) {
                    decimalPart = decimalPart * DECIMAL_BASE + number
                } else {
                    integerPart = integerPart * DECIMAL_BASE + number
                }
            }

            else -> {
                return null
            }
        }
        idx++
    }

    if (decimalIdx != -1) {
        decimalPart /= 10.0.pow((len - decimalIdx - 1).toDouble())
    }

    return if (isNegative) -(integerPart + decimalPart) else integerPart + decimalPart
}

/** @see PlaceholderManager.translatePlaceholders */
fun String.translatePlaceholders(context: PlaceholderContext) =
    PlaceholderManager.translatePlaceholders(this, context)

/** @see PlaceholderManager.findPlaceholdersIn */
fun String.findPlaceholders(): List<String> =
    PlaceholderManager.findPlaceholdersIn(this)

/**
 * Get the display name of this point type, from `point-names.<type>` in config.yml.
 *
 * @return The formatted name, or this string if none is set.
 */
fun String.toFriendlyPointName() =
    plugin.configYml.getFormattedStringOrNull("point-names.$this") ?: this

/**
 * Parse this legacy (bukkit) string into a component.
 *
 * Reads the section sign (`§`) as the colour character, including the `§x§R§R§G§G§B§B`
 * repeated-character form used for hex colours. Results are cached.
 *
 * @return The component.
 * @see StringUtils.toComponent
 */
fun String.toComponent(): Component =
    StringUtils.toComponent(this)

/**
 * Parse this JSON string into a component.
 *
 * @return The component, or an empty component if the string is empty or is not valid
 * component JSON.
 * @see StringUtils.jsonToComponent
 */
fun String.jsonToComponent(): Component =
    StringUtils.jsonToComponent(this)

/**
 * Format this string for display, translating colour codes and, optionally, placeholders.
 *
 * When [formatPlaceholders] is true, `%placeholder%` placeholders (the PlaceholderAPI format)
 * are resolved against [player] first. This is the default when a [player] is given.
 *
 * Colour codes are then processed in this order:
 * 1. MiniMessage tags, such as `<red>` and `<bold>`.
 * 2. Ampersand legacy codes: `&` followed by any of `0`-`9`, `a`-`f`, `k`-`o`, `r` or `x`
 *    (case insensitive), converted to the equivalent `§` code.
 * 3. Gradients, in any of the forms `<GRADIENT:RRGGBB>text</GRADIENT:RRGGBB>`,
 *    `<GRADIENT:#RRGGBB>…</GRADIENT:#RRGGBB>`, `<G:RRGGBB>…</G:RRGGBB>`,
 *    `<G:#RRGGBB>…</G:#RRGGBB>`, `<G#RRGGBB>…</G#RRGGBB>`, `<#:RRGGBB>…</#:RRGGBB>`,
 *    `{#:RRGGBB}…{/#:RRGGBB}` and `{#RRGGBB>}…{#RRGGBB<}`.
 * 4. Hex colours, in any of the forms `&#RRGGBB`, `{#RRGGBB}` and `<#RRGGBB>`.
 *
 * The result is a legacy string using `§`, with hex colours in the `§x§R§R§G§G§B§B` form.
 *
 * @param player             The player to translate placeholders with respect to.
 * @param formatPlaceholders If placeholders should be translated as well as colour codes.
 * @return The formatted string.
 * @see StringUtils.format
 */
fun String.formatEco(
    player: Player? = null,
    formatPlaceholders: Boolean = player != null
) = StringUtils.format(
    this,
    player,
    if (formatPlaceholders) StringUtils.FormatOption.WITH_PLACEHOLDERS else StringUtils.FormatOption.WITHOUT_PLACEHOLDERS
)

/**
 * Format this string for display, translating `%placeholder%` placeholders against a context
 * and then translating colour codes.
 *
 * Placeholders are always translated by this overload. The colour code formats processed are
 * exactly those listed on [String.formatEco].
 *
 * @param context The context to translate placeholders with respect to.
 * @return The formatted string.
 * @see StringUtils.format
 */
fun String.formatEco(
    context: PlaceholderContext
) = StringUtils.format(
    this,
    context
)

/**
 * Split this string around a separator, but only where the separator is surrounded by spaces.
 *
 * The separator is matched literally, not as a regex. For example, splitting
 * `"hello ? how are you"` around `"?"` splits, but splitting `"hello? how are you"` does not.
 * The spaces around the separator are consumed along with it.
 *
 * @param separator The separator to split around.
 * @return The parts of the string, as an array.
 * @see StringUtils.splitAround
 */
fun String.splitAround(separator: String): Array<String> =
    StringUtils.splitAround(this, separator)

/**
 * Replace every occurrence of a literal substring in this string.
 *
 * Behaves like `String.replace`, but is faster because it pre-sizes its buffer rather than
 * going via a regex.
 *
 * @param target      The substring to replace.
 * @param replacement The string to replace it with.
 * @return The resulting string, or the receiver itself if the target does not occur.
 * @see StringUtils.replaceQuickly
 */
fun String.replaceQuickly(target: String, replacement: String): String =
    StringUtils.replaceQuickly(this, target, replacement)

/**
 * Wrap this string into lines of roughly a given width, preserving colours and decorations
 * across the line break.
 *
 * The string is broken at the first whitespace character after a line has passed [width]
 * characters, so individual lines may run slightly over it. The width is counted in characters
 * of the parsed component, not in bytes or pixels.
 *
 * @param width          The target length of each line, in characters.
 * @param preserveMargin If the receiver's leading whitespace margin should be re-applied to the
 *                       start of every line after the first.
 * @return The wrapped lines, as legacy strings.
 * @see StringUtils.lineWrap
 */
fun String.lineWrap(width: Int, preserveMargin: Boolean = true): List<String> =
    StringUtils.lineWrap(this, width, preserveMargin)

/**
 * The margin of this string: the number of leading whitespace characters before its trimmed
 * content begins.
 *
 * @see StringUtils.getMargin
 */
val String.margin: Int
    get() = StringUtils.getMargin(this)

/**
 * Parse a colour from a hex string, e.g. `00ff00` or `#00ff00`.
 *
 * @return The colour, or null if the string is not a valid hex colour.
 */
fun String.toParticleColor(): Color? {
    val hex = this.removePrefix("#").toIntOrNull(16) ?: return null

    return try {
        Color.fromRGB(hex)
    } catch (_: IllegalArgumentException) {
        null
    }
}

/**
 * Parse a particle size, where null means the size was not specified.
 *
 * @return The size, defaulting to 1.0, or null if the string is not a valid size.
 */
fun String?.toParticleSize(): Float? {
    this ?: return 1.0f

    return this.toFloatOrNull()?.coerceAtLeast(MIN_MULTIPLIER)
}

/**
 * Replace several placeholders in this string, in order.
 *
 * @param replacements The placeholders and their values.
 * @return The string with every placeholder replaced by its value.
 */
fun String.replaceEach(vararg replacements: Pair<String, String>): String = replaceEach(replacements.asList())

/**
 * Replace several placeholders in this string, in order.
 *
 * @param replacements The placeholders and their values.
 * @return The string with every placeholder replaced by its value.
 */
fun String.replaceEach(replacements: List<Pair<String, String>>): String =
    replacements.fold(this) { text, (placeholder, value) -> text.replace(oldValue = placeholder, newValue = value) }
