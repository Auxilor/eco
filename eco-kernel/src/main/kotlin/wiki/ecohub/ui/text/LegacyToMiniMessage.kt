package wiki.ecohub.ui.text

import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import java.util.ArrayDeque
import java.util.Collections
import java.util.Locale
import java.util.regex.Matcher
import java.util.regex.Pattern

private const val HEX_CODE_LENGTH = 14
private val TAG_SEPARATOR = Regex("[: ]")
private const val FIRST_HEX_DIGIT = 3
private const val LAST_HEX_DIGIT = 13
private const val HEX_RADIX = 16

/**
 * Converts legacy formatting codes into MiniMessage tags.
 *
 * Legacy colour codes reset every decoration, and a reset code clears every colour and
 * decoration, so the tags this opens are closed again at those points. Tags that were already
 * MiniMessage are passed through untouched, and their colours and decorations are reset at those
 * points too, as legacy formatting always did. Other MiniMessage tags, such as fonts and hover
 * text, are kept open. A MiniMessage colour tag or closing tag resets the legacy formatting
 * before it, for the same reason.
 */
object LegacyToMiniMessage {
    /**
     * MiniMessage tags that set a colour.
     */
    private val COLOR_TAGS = setOf("color", "colour", "c", "gradient", "rainbow", "transition", "pride")

    /**
     * MiniMessage tags that set a decoration, other than the full decoration names.
     */
    private val DECORATION_ALIASES = setOf("b", "i", "em", "u", "st", "obf")

    /**
     * MiniMessage tags that never need closing.
     */
    private val SELF_CLOSING_TAGS = setOf(
        "sprite", "head", "newline", "br", "selector", "sel", "score", "nbt", "data",
        "keybind", "key", "lang", "tr", "translate", "lang_or", "tr_or", "translate_or"
    )

    /**
     * Quoted MiniMessage tag arguments, which hold text of their own.
     */
    private val QUOTED_ARGUMENT_PATTERN = Pattern.compile(
        ":(?:'((?:[^'\\\\]|\\\\.)*+)'|\"((?:[^\"\\\\]|\\\\.)*+)\")",
        Pattern.DOTALL
    )

    /**
     * Characters that quote a tag argument.
     */
    private val QUOTES = setOf('\'', '"')

    /**
     * Sprite and player head tags.
     */
    private val OBJECT_TAG_PATTERN = Pattern.compile(
        "<(sprite|head)(:[^>]*)?>",
        Pattern.CASE_INSENSITIVE
    )

    /**
     * Convert legacy codes to MiniMessage tags.
     *
     * @param legacy The text with legacy codes.
     * @return The text with MiniMessage tags.
     */
    @JvmStatic
    fun convert(legacy: String): String = Conversion(legacy).run()

    /**
     * Remove sprite and head tags, for servers that can't show them.
     *
     * @param message The MiniMessage text.
     * @return The text without object tags.
     */
    @JvmStatic
    fun stripObjectTags(message: String): String = OBJECT_TAG_PATTERN.matcher(message).replaceAll("")

    private fun isFormatTag(name: String): Boolean {
        val decoration = name.removePrefix("!")

        return isColorTag(name) ||
            decoration in DECORATION_ALIASES ||
            TextDecoration.NAMES.value(decoration) != null
    }

    private fun isColorTag(name: String): Boolean = name.startsWith("#") || name in COLOR_TAGS || NamedTextColor.NAMES.value(name) != null

    /**
     * A tag open at the current point.
     *
     * @property name The tag name.
     * @property user If the tag was written as MiniMessage, rather than opened for a legacy code.
     * @property text The tag as written, to open it again after a reset.
     */
    private data class OpenTag(val name: String, val user: Boolean, val text: String)

    /**
     * One conversion of a string.
     *
     * @param legacy The text with legacy codes.
     */
    private class Conversion(private val legacy: String) {
        /**
         * The converted text.
         */
        private val builder = StringBuilder(legacy.length + 16)

        /**
         * The open tags, innermost first.
         */
        private val open = ArrayDeque<OpenTag>()

        /**
         * MiniMessage tags that a legacy code reset, whose closing tags must be dropped.
         */
        private val resetUserTags: MutableList<String> = Collections.synchronizedList(ArrayList())

        /**
         * Run the conversion.
         *
         * @return The text with MiniMessage tags.
         */
        fun run(): String {
            var index = 0

            while (index < legacy.length) {
                index += convertAt(index)
            }

            closeLegacy()

            return builder.toString()
        }

        private fun convertAt(index: Int): Int {
            val character = legacy[index]
            val tagLength = if (character == '<') userTag(index) else 0

            return when {
                tagLength > 0 -> tagLength
                character == '§' && index + 1 < legacy.length -> convertCode(index)
                else -> appendLiteral(character)
            }
        }

        private fun appendLiteral(character: Char): Int {
            builder.append(character)
            return 1
        }

        private fun convertCode(index: Int): Int {
            val code = legacy[index + 1].lowercaseChar()

            if (code == 'x' && isHexSequence(index)) {
                openHexColor(index)
                return HEX_CODE_LENGTH
            }

            val format = LegacyComponentSerializer.parseChar(code) ?: return appendLiteral(legacy[index])
            val color = format.color() as? NamedTextColor
            val decoration = format.decoration()

            if (color == null && decoration != null) {
                openLegacy(TextDecoration.NAMES.keyOrThrow(decoration))
            } else {
                reset()
                color?.let { openLegacy(NamedTextColor.NAMES.keyOrThrow(it)) }
            }

            return 2
        }

        private fun openHexColor(index: Int) {
            reset()
            builder.append("<color:#")

            for (offset in FIRST_HEX_DIGIT..LAST_HEX_DIGIT step 2) {
                builder.append(legacy[index + offset].lowercaseChar())
            }

            builder.append('>')
            open.push(OpenTag("color", false, ""))
        }

        private fun openLegacy(name: String) {
            builder.append('<').append(name).append('>')
            open.push(OpenTag(name, false, ""))
        }

        /**
         * Track and write a MiniMessage tag starting at an index. Legacy codes in its quoted
         * arguments are converted on their own. A closing tag resets the legacy formatting after
         * it, and is dropped if a legacy code already reset its tag.
         *
         * Builds with a StringBuffer, as Matcher#appendReplacement(StringBuilder) is Java 9+.
         *
         * @param start The index of the opening bracket.
         * @return The number of characters this wrote or dropped, or 0 to copy the tag as text.
         */
        private fun userTag(start: Int): Int {
            val end = tagEnd(start)

            if (end < 0 || start > 0 && legacy[start - 1] == '\\') {
                return 0
            }

            val tag = legacy.substring(startIndex = start + 1, endIndex = end)
            val closing = tag.startsWith("/")
            val name = tag.substring(if (closing) 1 else 0).split(TAG_SEPARATOR, 2)[0].lowercase(Locale.ROOT)

            if (closing) {
                return closeTag(name, start, end)
            }

            val opens = !tag.endsWith("/") && name !in SELF_CLOSING_TAGS && name != "reset"

            if (name == "reset") {
                open.clear()
                resetUserTags.clear()
            } else if (opens && isColorTag(name)) {
                closeLegacy()
            }

            val tagStart = builder.length
            appendTag(tag)

            if (opens) {
                open.push(OpenTag(name, true, builder.substring(tagStart)))
            }

            return end - start + 1
        }

        /**
         * Find the closing bracket outside quoted arguments, which may contain nested tags.
         *
         * @param start The index of the opening bracket.
         * @return The closing bracket index, or -1 for an incomplete tag.
         */
        private fun tagEnd(start: Int): Int {
            val argument = QUOTED_ARGUMENT_PATTERN.matcher(legacy)
            var index = start + 1

            while (index < legacy.length && legacy[index] != '>') {
                val isQuoted = legacy[index] == ':' && legacy.getOrNull(index + 1) in QUOTES

                index = when {
                    !isQuoted -> index + 1
                    argument.region(index, legacy.length).lookingAt() -> argument.end()
                    else -> legacy.length
                }
            }

            return if (index < legacy.length) index else -1
        }

        private fun closeTag(name: String, start: Int, end: Int): Int {
            if (closeUser(name)) {
                builder.append(legacy, start, end + 1)
            } else if (!resetUserTags.remove(name)) {
                return 0
            }

            closeLegacy()
            return end - start + 1
        }

        private fun appendTag(tag: String) {
            val matcher = QUOTED_ARGUMENT_PATTERN.matcher(tag)
            builder.append('<')

            val buffer = StringBuffer()
            while (matcher.find()) {
                val quote = matcher.group()[1]
                val argument = matcher.group(1) ?: matcher.group(2)
                matcher.appendReplacement(buffer, Matcher.quoteReplacement(":$quote${convert(argument)}$quote"))
            }

            matcher.appendTail(buffer)
            builder.append(buffer)
            builder.append('>')
        }

        /**
         * Close an open MiniMessage tag, closing the legacy tags inside it first. The closing tag
         * itself is not written.
         *
         * @param name The tag name.
         * @return If the tag was open.
         */
        private fun closeUser(name: String): Boolean {
            if (open.none { it.user && it.name == name }) {
                return false
            }

            while (open.isNotEmpty()) {
                val tag = open.pop()

                if (tag.user && tag.name == name) {
                    return true
                }

                if (!tag.user) {
                    builder.append("</").append(tag.name).append('>')
                }
            }

            return true
        }

        /**
         * Close the legacy tags at the top of the stack, up to the first MiniMessage tag.
         */
        private fun closeLegacy() {
            while (open.isNotEmpty() && !open.peek().user) {
                builder.append("</").append(open.pop().name).append('>')
            }
        }

        /**
         * Reset every colour and decoration, as a legacy colour or reset code does. MiniMessage
         * tags that set neither are opened again after the reset.
         */
        private fun reset() {
            if (open.none { it.user }) {
                closeLegacy()
                return
            }

            builder.append("<reset>")
            val kept = ArrayDeque<OpenTag>()

            for (tag in open) {
                if (!tag.user) {
                    continue
                }

                if (isFormatTag(tag.name)) {
                    resetUserTags.add(tag.name)
                } else {
                    kept.push(tag)
                }
            }

            open.clear()

            for (tag in kept) {
                builder.append(tag.text)
                open.push(tag)
            }
        }

        private fun isHexSequence(start: Int): Boolean {
            if (start + HEX_CODE_LENGTH > legacy.length) {
                return false
            }

            for (offset in 2 until HEX_CODE_LENGTH step 2) {
                if (legacy[start + offset] != '§' || Character.digit(legacy[start + offset + 1], HEX_RADIX) < 0) {
                    return false
                }
            }

            return true
        }
    }
}
