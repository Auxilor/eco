@file:JvmName("StringUtilsExtensions")

package wiki.ecohub.ui.text

import com.google.gson.JsonSyntaxException
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.JoinConfiguration
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.md_5.bungee.api.ChatColor
import org.bukkit.entity.Player
import wiki.ecohub.core.Eco
import wiki.ecohub.core.stdlib.ClassUtils
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderManager
import wiki.ecohub.ui.text.StringUtils.format
import wiki.ecohub.ui.text.StringUtils.formatToComponent
import wiki.ecohub.ui.text.StringUtils.formatToRichComponent
import java.awt.Color
import java.time.Duration
import java.util.regex.Pattern
import kotlin.math.abs
import kotlin.math.floor

private const val HEX_RADIX = 16

/**
 * Utilities / API methods for strings.
 *
 * The formatting methods on this class all produce legacy (section sign) coloured text. They apply
 * the following, in order:
 * 1. Placeholders of the form `%placeholder%`, only when a [PlaceholderContext] is given or the
 *    [FormatOption.WITH_PLACEHOLDERS] option is used. Placeholders are resolved through
 *    [PlaceholderManager], so providers such as PlaceholderAPI are honoured.
 * 2. MiniMessage tags.
 * 3. Legacy colour and formatting codes written with an ampersand, such as `&a` or `&l`.
 * 4. Gradients, written as `<GRADIENT:RRGGBB>text</GRADIENT:RRGGBB>`. The `GRADIENT` keyword may
 *    be abbreviated to `G` and the hex may be prefixed with `#`, and the equivalent forms
 *    `<G#RRGGBB>text</G#RRGGBB>`, `<#:RRGGBB>text</#:RRGGBB>`, `{#:RRGGBB}text{/#:RRGGBB}` and
 *    `{#RRGGBB>}text{#RRGGBB<}` are also accepted. Formatting codes inside a gradient are
 *    stripped out and reapplied to every character of it.
 * 5. Single hex colours, written as `&#RRGGBB`, `{#RRGGBB}` or `<#RRGGBB>`.
 *
 * Formatted strings are cached for ten seconds, so repeatedly formatting the same string is cheap.
 */
object StringUtils {
    /**
     * If the server's Adventure can show sprites and player heads in text.
     */
    private val HAS_OBJECT_COMPONENTS: Boolean = ClassUtils.exists("net.kyori.adventure.text.ObjectComponent")

    /**
     * If the server's Adventure has text shadows.
     *
     * Checks the method: on an older server, the ShadowColor class can still load from eco's own Adventure library.
     */
    private val HAS_SHADOWS: Boolean = Component::class.java.methods.any { it.name == "shadowColor" && it.parameterCount == 0 }

    /**
     * Color map, mapping decoration codes to their [ChatColor] equivalents so that
     * decorations used inside a gradient can be stripped out and reapplied per character.
     */
    private val COLOR_MAP = mapOf(
        "&l" to ChatColor.BOLD,
        "&o" to ChatColor.ITALIC,
        "&n" to ChatColor.UNDERLINE,
        "&m" to ChatColor.STRIKETHROUGH,
        "&k" to ChatColor.MAGIC,
        "§l" to ChatColor.BOLD,
        "§o" to ChatColor.ITALIC,
        "§n" to ChatColor.UNDERLINE,
        "§m" to ChatColor.STRIKETHROUGH,
        "§k" to ChatColor.MAGIC
    )

    /**
     * Regexes for gradients.
     */
    private val GRADIENT_PATTERNS = listOf(
        Pattern.compile("<GRADIENT:([0-9A-Fa-f]{6})>(.*?)</GRADIENT:([0-9A-Fa-f]{6})>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<GRADIENT:#([0-9A-Fa-f]{6})>(.*?)</GRADIENT:#([0-9A-Fa-f]{6})>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<G:([0-9A-Fa-f]{6})>(.*?)</G:([0-9A-Fa-f]{6})>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<G:#([0-9A-Fa-f]{6})>(.*?)</G:#([0-9A-Fa-f]{6})>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<G#([0-9A-Fa-f]{6})>(.*?)</G#([0-9A-Fa-f]{6})>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<#:([0-9A-Fa-f]{6})>(.*?)</#:([0-9A-Fa-f]{6})>"),
        Pattern.compile("\\{#:([0-9A-Fa-f]{6})}(.*?)\\{/#:([0-9A-Fa-f]{6})}"),
        Pattern.compile("\\{#([0-9A-Fa-f]{6})>}(.*?)\\{#([0-9A-Fa-f]{6})<}")
    )

    /**
     * Regexes for hex codes.
     */
    private val HEX_PATTERNS = listOf(
        Pattern.compile("&#([A-Fa-f0-9]{6})"),
        Pattern.compile("\\{#([A-Fa-f0-9]{6})}"),
        Pattern.compile("<#([A-Fa-f0-9]{6})>")
    )

    /**
     * Legacy serializer.
     */
    private val LEGACY_COMPONENT_SERIALIZER = LegacyComponentSerializer.builder()
        .character('§')
        .useUnusualXRepeatedCharacterHexFormat()
        .hexColors()
        .build()

    /**
     * GSON serializer.
     */
    private val GSON_COMPONENT_SERIALIZER = GsonComponentSerializer.builder()
        .build()

    /**
     * String format cache.
     */
    private val STRING_FORMAT_CACHE = EcoCache.builder<String, String>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build { processFormatting(it) }

    /**
     * Rich MiniMessage cache.
     */
    private val RICH_MINI_MESSAGE_CACHE = EcoCache.builder<String, String>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build { toRichMiniMessage(it) }

    /**
     * Rich format cache.
     */
    private val RICH_FORMAT_CACHE = EcoCache.builder<String, Component>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build { MiniMessage.miniMessage().deserialize(checkNotNull(RICH_MINI_MESSAGE_CACHE[it])) }

    /**
     * Json -> Component Cache.
     */
    private val JSON_TO_COMPONENT = EcoCache.builder<String, Component>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build()

    /**
     * Component -> Json Cache.
     */
    private val COMPONENT_TO_JSON = EcoCache.builder<Component, String>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build()

    /**
     * Legacy -> Component Cache.
     */
    private val LEGACY_TO_COMPONENT = EcoCache.builder<String, Component>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build()

    /**
     * Component -> Legacy Cache.
     */
    private val COMPONENT_TO_LEGACY = EcoCache.builder<Component, String>()
        .expireAfterAccess(Duration.ofSeconds(10))
        .build()

    /**
     * Empty JSON.
     */
    private val EMPTY_JSON = GSON_COMPONENT_SERIALIZER.serialize(Component.empty())

    /**
     * Regex map for splitting values, caching a pattern that matches the literal separator
     * surrounded by single spaces.
     */
    private val SPACE_AROUND_CHARACTER = EcoCache.builder<String, Pattern>()
        .build { Pattern.compile("( " + Pattern.quote(it) + " )") }

    /**
     * Format a list of strings.
     *
     * Converts color codes and placeholders.
     *
     * @param list The messages to format.
     * @return A new list of the messages, formatted.
     */
    @JvmStatic
    fun formatList(list: List<String>): List<String> = formatList(list, null as Player?)

    /**
     * Format a list of strings.
     *
     * Converts color codes and placeholders for a player.
     *
     * @param list   The messages to format.
     * @param player The player to translate placeholders with respect to, or null for none.
     * @return A new list of the messages, formatted.
     */
    @JvmStatic
    fun formatList(
        list: List<String>,
        player: Player?
    ): List<String> = formatList(list, player, FormatOption.WITH_PLACEHOLDERS)

    /**
     * Format a list of strings.
     *
     * Converts color codes and placeholders if specified.
     *
     * @param list   The messages to format.
     * @param option The format option.
     * @return A new list of the messages, formatted.
     */
    @JvmStatic
    fun formatList(
        list: List<String>,
        option: FormatOption
    ): List<String> = formatList(list, null, option)

    /**
     * Format a list of strings.
     *
     * Converts color codes, and placeholders if the option asks for them.
     *
     * @param list   The messages to format.
     * @param player The player to translate placeholders with respect to, or null for none.
     * @param option The options.
     * @return A new list of the messages, formatted.
     */
    @JvmStatic
    fun formatList(
        list: List<String>,
        player: Player?,
        option: FormatOption
    ): List<String> = list.mapTo(ArrayList()) { format(it, player, option) }

    /**
     * Format a list of strings.
     *
     * Converts color codes and placeholders.
     *
     * @param list    The messages to format.
     * @param context The context to translate placeholders with respect to.
     * @return A new list of the messages, formatted.
     */
    @JvmStatic
    fun formatList(
        list: List<String>,
        context: PlaceholderContext
    ): List<String> = list.mapTo(ArrayList()) { format(it, context) }

    /**
     * Format a string.
     *
     * Converts color codes and placeholders.
     *
     * @param message The message to translate.
     * @return The message, formatted.
     * @see StringUtils.format
     */
    @JvmStatic
    fun format(message: String): String = format(message, null as Player?)

    /**
     * Format a string.
     *
     * Converts color codes and placeholders for a player.
     *
     * @param message The message to format.
     * @param player  The player to translate placeholders with respect to, or null for none.
     * @return The message, formatted.
     */
    @JvmStatic
    fun format(
        message: String,
        player: Player?
    ): String = format(message, player, FormatOption.WITH_PLACEHOLDERS)

    /**
     * Format a string.
     *
     * Converts color codes and placeholders if specified.
     *
     * @param message The message to translate.
     * @param option  The format option.
     * @return The message, formatted.
     * @see StringUtils.format
     */
    @JvmStatic
    fun format(
        message: String,
        option: FormatOption
    ): String = format(message, null, option)

    /**
     * Format a string to a component.
     *
     * Converts color codes and placeholders.
     *
     * @param message The message to translate.
     * @return The message, formatted, as a component.
     * @see StringUtils.format
     */
    @JvmStatic
    fun formatToComponent(message: String): Component = formatToComponent(message, null as Player?)

    /**
     * Format a string to a component.
     *
     * Converts color codes and placeholders for a player.
     *
     * @param message The message to format.
     * @param player  The player to translate placeholders with respect to, or null for none.
     * @return The message, formatted, as a component.
     */
    @JvmStatic
    fun formatToComponent(
        message: String,
        player: Player?
    ): Component = formatToComponent(message, player, FormatOption.WITH_PLACEHOLDERS)

    /**
     * Format a string to a component.
     *
     * Converts color codes and placeholders if specified.
     *
     * @param message The message to translate.
     * @param option  The format option.
     * @return The message, formatted, as a component.
     * @see StringUtils.format
     */
    @JvmStatic
    fun formatToComponent(
        message: String,
        option: FormatOption
    ): Component = formatToComponent(message, null, option)

    /**
     * Format a string to a component.
     *
     * Converts color codes, and placeholders if the option asks for them.
     *
     * @param message The message to format.
     * @param player  The player to translate placeholders with respect to, or null for none.
     * @param option  The format options.
     * @return The message, formatted, as a component.
     */
    @JvmStatic
    fun formatToComponent(
        message: String,
        player: Player?,
        option: FormatOption
    ): Component = toComponent(format(message, player, option))

    /**
     * Format a string.
     *
     * Converts color codes, and placeholders if the option asks for them. With
     * [FormatOption.WITHOUT_PLACEHOLDERS] the player is ignored entirely.
     *
     * @param message The message to format.
     * @param player  The player to translate placeholders with respect to, or null for none.
     * @param option  The format options.
     * @return The message, formatted.
     */
    @JvmStatic
    fun format(
        message: String,
        player: Player?,
        option: FormatOption
    ): String {
        if (option == FormatOption.WITH_PLACEHOLDERS) {
            return format(
                message,
                PlaceholderContext(player)
            )
        }

        return checkNotNull(STRING_FORMAT_CACHE[message])
    }

    /**
     * Format a string to a component.
     *
     * Converts color codes and placeholders.
     *
     * @param message The message to translate.
     * @param context The placeholder context.
     * @return The message, formatted, as a component.
     * @see StringUtils.format
     */
    @JvmStatic
    fun formatToComponent(
        message: String,
        context: PlaceholderContext
    ): Component = toComponent(format(message, context))

    /**
     * Format a string to a component, keeping everything MiniMessage can express.
     *
     * Unlike [formatToComponent], the text never passes through legacy strings,
     * so sprites, player heads, fonts, translatable text and hover content are kept.
     * Placeholders are not translated by this overload.
     *
     * @param message The message to format.
     * @return The message, formatted, as a component.
     */
    @JvmStatic
    fun formatToRichComponent(message: String): Component = checkNotNull(RICH_FORMAT_CACHE[message])

    /**
     * Format a string to a component, keeping everything MiniMessage can express.
     *
     * Placeholder values are inserted as components and never parsed as MiniMessage, so a player
     * can't inject click events or other tags through a name or any other value they control.
     * Legacy colour codes in a value apply to that value only. Placeholders without a value are kept as they are.
     *
     * @param message The message to format.
     * @param context The context to translate placeholders with respect to.
     * @return The message, formatted, as a component.
     * @see formatToRichComponent
     */
    @JvmStatic
    fun formatToRichComponent(
        message: String,
        context: PlaceholderContext
    ): Component {
        val evaluated = if ('{' in message) Eco.get().translateExpressions(message, context) else message
        val placeholders = PlaceholderManager.findPlaceholdersIn(evaluated)

        if (placeholders.isEmpty()) {
            return formatToRichComponent(evaluated)
        }

        var template = evaluated
        val resolver = TagResolver.builder()

        for ((index, placeholder) in placeholders.withIndex()) {
            val value = PlaceholderManager.translatePlaceholders(placeholder, context)

            if (value == placeholder) {
                continue
            }

            val tag = "eco_placeholder_$index"
            template = template.replace(oldValue = placeholder, newValue = "<$tag/>")
            resolver.resolver(
                Placeholder.component(
                    tag,
                    toComponent(translateLegacyCodes(value))
                )
            )
        }

        return MiniMessage.miniMessage().deserialize(checkNotNull(RICH_MINI_MESSAGE_CACHE[template]), resolver.build())
    }

    /**
     * Format a string to a component, if legacy strings can't hold all of it.
     *
     * Fonts, hover and click events, shadows, sprites and translatable text only exist in components.
     *
     * @param message The message to format.
     * @param context The context to translate placeholders with respect to.
     * @return The message as by [formatToRichComponent], or null if [format] keeps everything in it.
     */
    @JvmStatic
    fun formatToRichComponentOrNull(
        message: String,
        context: PlaceholderContext
    ): Component? {
        if ('<' !in message) {
            return null
        }

        return formatToRichComponent(message, context).takeIf { !fitsLegacy(it) }
    }

    /**
     * If a legacy string can hold everything in a component.
     *
     * @param component The component.
     * @return If it has no fonts, events, shadows or other content that only components have.
     */
    internal fun fitsLegacy(component: Component): Boolean = component is TextComponent &&
        component.font() == null &&
        component.hoverEvent() == null &&
        component.clickEvent() == null &&
        component.insertion() == null &&
        (!HAS_SHADOWS || component.shadowColor() == null) &&
        component.children().all { fitsLegacy(it) }

    /**
     * Format a string.
     *
     * Converts color codes and placeholders.
     *
     * @param message The message to format.
     * @param context The context to translate placeholders with respect to.
     * @return The message, formatted.
     */
    @JvmStatic
    fun format(
        message: String,
        context: PlaceholderContext
    ): String = checkNotNull(STRING_FORMAT_CACHE[PlaceholderManager.translatePlaceholders(message, context)])

    // Run MiniMessage first so it doesn't complain
    private fun processFormatting(message: String): String = translateLegacyCodes(translateMiniMessage(message))

    private fun toRichMiniMessage(message: String): String {
        val processedMessage = LegacyToMiniMessage.convert(translateLegacyCodes(message))

        if (!HAS_OBJECT_COMPONENTS) {
            return LegacyToMiniMessage.stripObjectTags(processedMessage)
        }

        return processedMessage
    }

    private fun translateLegacyCodes(message: String): String = translateHexColorCodes(translateGradients(ChatColor.translateAlternateColorCodes('&', message)))

    private fun translateMiniMessage(message: String): String = Eco.get().formatMiniMessage(message)

    private fun translateHexColorCodes(message: String): String = HEX_PATTERNS.fold(message) { processedMessage, pattern -> translateHexColorCodes(processedMessage, pattern) }

    private fun translateHexColorCodes(
        message: String,
        pattern: Pattern
    ): String {
        val matcher = pattern.matcher(message)

        val builder = StringBuffer(message.length + 4 * 8)
        while (matcher.find()) {
            val group = matcher.group(1)
            matcher.appendReplacement(
                builder,
                "x$group".map { digit -> "${ChatColor.COLOR_CHAR}$digit" }.joinToString("")
            )
        }

        return matcher.appendTail(builder).toString()
    }

    private fun processGradients(
        string: String,
        start: Color,
        end: Color
    ): String {
        var processedString = string
        val modifiers = ArrayList<ChatColor>()
        for ((code, modifier) in COLOR_MAP) {
            if (code in processedString) {
                modifiers.add(modifier)
            }
            processedString = processedString.replace(oldValue = code, newValue = "")
        }

        val builder = StringBuilder()
        val colors = getGradientColors(start, end, processedString.length)
        for (i in processedString.indices) {
            builder.append(colors[i])
            modifiers.forEach { builder.append(it) }
            builder.append(processedString[i])
        }
        return builder.toString()
    }

    private fun getGradientColors(
        start: Color,
        end: Color,
        step: Int
    ): Array<ChatColor?> {
        val colors = arrayOfNulls<ChatColor>(maxOf(a = step, b = 0))
        if (step <= 0) {
            return colors
        }
        if (step == 1) {
            colors[0] = ChatColor.of(start)
            return colors
        }
        val stepR = abs(start.red - end.red) / (step - 1)
        val stepG = abs(start.green - end.green) / (step - 1)
        val stepB = abs(start.blue - end.blue) / (step - 1)
        val directionR = if (start.red < end.red) 1 else -1
        val directionG = if (start.green < end.green) 1 else -1
        val directionB = if (start.blue < end.blue) 1 else -1

        for (i in 0 until step) {
            colors[i] = ChatColor.of(
                Color(
                    start.red + stepR * i * directionR,
                    start.green + stepG * i * directionG,
                    start.blue + stepB * i * directionB
                )
            )
        }
        return colors
    }

    private fun translateGradients(string: String): String {
        var processedString = string
        for (pattern in GRADIENT_PATTERNS) {
            val matcher = pattern.matcher(string)
            while (matcher.find()) {
                val start = matcher.group(1)
                val end = matcher.group(3)
                val content = matcher.group(2)
                processedString = processedString.replace(
                    oldValue = matcher.group(),
                    processGradients(string = content, start = Color(start.toInt(HEX_RADIX)), end = Color(end.toInt(HEX_RADIX)))
                )
            }
        }
        return processedString
    }

    /**
     * Internal implementation of [String.valueOf].
     * Formats collections and doubles better.
     *
     * Doubles are rendered with [NumberUtils.format], and collections are rendered
     * by converting each element with this method and joining them with `", "`. Null becomes
     * the literal string `"null"`; everything else falls back to [String.valueOf].
     *
     * @param value The object to convert to string, may be null.
     * @return The object stringified.
     */
    @JvmStatic
    fun toNiceString(value: Any?): String {
        return when (value) {
            null -> "null"
            is Int -> value.toString()
            is String -> value
            is Double -> NumberUtils.format(value)
            is Collection<*> -> value.joinToString(", ") { toNiceString(it) }
            else -> value.toString()
        }
    }

    /**
     * Remove a string of characters from the start of a string.
     *
     * @param string The string to remove the prefix from.
     * @param prefix The substring to remove.
     * @return The string with the prefix removed, or the string unchanged if it did not start
     *         with the prefix.
     */
    @JvmStatic
    fun removePrefix(
        string: String,
        prefix: String
    ): String = string.removePrefix(prefix)

    /**
     * Convert legacy string to JSON.
     *
     * @param legacy The legacy string, may be null.
     * @return The JSON String, or the JSON for an empty component if the input is null.
     */
    @JvmStatic
    fun legacyToJson(legacy: String?): String = componentToJson(toComponent(legacy))

    /**
     * Convert JSON string to legacy.
     *
     * @param json The JSON string, may be null.
     * @return The legacy string, or an empty string if the input is null, empty, or invalid JSON.
     */
    @JvmStatic
    fun jsonToLegacy(json: String?): String = toLegacy(jsonToComponent(json))

    /**
     * Convert Component to JSON String.
     *
     * The component is wrapped in an empty parent with italics explicitly disabled, so that item
     * names and lore do not pick up the client's default italic styling.
     *
     * @param component The Component, may be null.
     * @return The JSON string, or the JSON for an empty component if the input is null or cannot
     *         be serialized.
     */
    @JvmStatic
    fun componentToJson(component: Component?): String {
        if (component == null) {
            return EMPTY_JSON
        }

        return COMPONENT_TO_JSON.get(component) { element ->
            try {
                GSON_COMPONENT_SERIALIZER.serialize(
                    Component.empty().decoration(TextDecoration.ITALIC, false).append(element)
                )
            } catch (_: JsonSyntaxException) {
                GSON_COMPONENT_SERIALIZER.serialize(Component.empty())
            }
        }
    }

    /**
     * Convert JSON String to Component.
     *
     * @param json The JSON String, may be null.
     * @return The component, or an empty component if the input is null, empty, or invalid JSON.
     */
    @JvmStatic
    fun jsonToComponent(json: String?): Component {
        if (json.isNullOrEmpty()) {
            return Component.empty()
        }

        return JSON_TO_COMPONENT.get(json) { element ->
            try {
                GSON_COMPONENT_SERIALIZER.deserialize(element)
            } catch (_: JsonSyntaxException) {
                Component.empty()
            }
        }
    }

    /**
     * Convert legacy (bukkit) text to Component.
     *
     * Section sign colour codes are read, including hex colours written in the
     * section-x-repeated form.
     *
     * @param legacy The legacy text, may be null.
     * @return The component, or an empty component if the input is null.
     */
    @JvmStatic
    fun toComponent(legacy: String?): Component = LEGACY_TO_COMPONENT.get(legacy.orEmpty()) { LEGACY_COMPONENT_SERIALIZER.deserialize(it) }

    /**
     * Convert Component to legacy (bukkit) text.
     *
     * Colours are written as section sign codes, with hex colours written in the
     * section-x-repeated form.
     *
     * @param component The component.
     * @return The legacy text.
     */
    @JvmStatic
    fun toLegacy(component: Component): String = COMPONENT_TO_LEGACY.get(component) { LEGACY_COMPONENT_SERIALIZER.serialize(it) }

    /**
     * Parse string into tokens.
     *
     * Tokens are separated by spaces, and a double-quoted run is kept as a single token even if it
     * contains spaces. A quote may be escaped with a backslash. The input is assumed to be
     * well-formed; an unterminated quote will cause an exception.
     *
     * Implementation notes:
     * - `i++`: Work until the next unescaped quote to handle quotes with
     *   spaces in them - assumes the input string is well-formatted
     * - `if (chars[i] == '\\')`: If the found quote is escaped, ignore it in the parsing
     *
     *   @param lookup The lookup string.
     *   @return An array of tokens to be processed.
     *   @author Shawn ([...](https://stackoverflow.com/questions/70606170/split-a-list-on-spaces-and-group-quoted-characters/70606653#70606653))
     */
    @JvmStatic
    fun parseTokens(lookup: String): Array<String> {
        val chars = lookup.toCharArray()
        val tokens = ArrayList<String>()
        val tokenBuilder = StringBuilder()
        var i = 0
        while (i < chars.size) {
            if (chars[i] == ' ') {
                tokens.add(tokenBuilder.toString())
                tokenBuilder.setLength(0)
            } else if (chars[i] == '"') {
                i++
                while (chars[i] != '"') {
                    if (chars[i] == '\\') {
                        i++
                    }
                    tokenBuilder.append(chars[i])
                    i++
                }
            } else {
                tokenBuilder.append(chars[i])
            }
            i++
        }
        tokens.add(tokenBuilder.toString())
        return tokens.toTypedArray()
    }

    /**
     * Split input string around separator surrounded by spaces.
     *
     * e.g. `splitAround("hello ? how are you", "?")` will split, but
     * `splitAround("hello? how are you", "?")` will not.
     *
     * The separator is matched literally, and the surrounding spaces are consumed along with it.
     *
     * @param input     Input string.
     * @param separator Separator.
     * @return The parts of the input either side of each separator.
     */
    @JvmStatic
    fun splitAround(
        input: String,
        separator: String
    ): Array<String> = checkNotNull(SPACE_AROUND_CHARACTER[separator]).split(input)

    /**
     * Create progress bar.
     *
     * The bar is always exactly the given number of characters long. Unless the bar is completely
     * full, exactly one character is drawn in the in-progress format, sitting between the complete
     * and incomplete sections. The three format strings are themselves run through
     * [format], so they may contain colour codes in any supported form.
     *
     * @param character        The bar character.
     * @param bars             The number of bars, which must be at least 2.
     * @param progress         The bar progress, between 0 and 1 inclusive.
     * @param completeFormat   The color of a complete bar section.
     * @param inProgressFormat The color of an in-progress bar section.
     * @param incompleteFormat The color of an incomplete bar section.
     * @return The progress bar.
     * @throws IllegalArgumentException If the progress is outside 0 to 1, or there are fewer than
     *                                  2 bars.
     */
    @JvmStatic
    fun createProgressBar(
        character: Char,
        bars: Int,
        progress: Double,
        completeFormat: String,
        inProgressFormat: String,
        incompleteFormat: String
    ): String {
        require(progress >= 0 && progress <= 1) { "Progress must be between 0 and 1!" }
        require(bars > 1) { "Must have at least 2 bars!" }

        val completeColor = format(completeFormat)
        val inProgressColor = format(inProgressFormat)
        val incompleteColor = format(incompleteFormat)

        val builder = StringBuilder()

        if (progress == 1.0) {
            builder.append(completeColor)
            builder.append(character.toString().repeat(bars))
            return builder.toString()
        }

        val completeBars = floor(progress * bars).toInt()
        val incompleteBars = bars - completeBars - 1

        if (completeBars > 0) {
            builder.append(completeColor)
                .append(character.toString().repeat(completeBars))
        }

        builder.append(inProgressColor)
            .append(character)

        if (incompleteBars > 0) {
            builder.append(incompleteColor)
                .append(character.toString().repeat(incompleteBars))
        }

        return builder.toString()
    }

    /**
     * Fast implementation of [String.replace].
     *
     * The target is matched literally, and all occurrences are replaced.
     *
     * @param input       The input string.
     * @param target      The target string.
     * @param replacement The replacement string.
     * @return The replaced string.
     */
    @JvmStatic
    fun replaceQuickly(
        input: String,
        target: String,
        replacement: String
    ): String {
        val targetLength = target.length

        var count = 0
        var index = input.indexOf(target)
        while (index != -1) {
            count++
            index = input.indexOf(target, index + targetLength)
        }

        if (count == 0) {
            return input
        }

        val inputLength = input.length

        val result = StringBuilder(inputLength + (replacement.length - targetLength) * count)

        var start = 0
        index = input.indexOf(target)
        while (index != -1) {
            result.append(input, start, index)
            result.append(replacement)
            start = index + targetLength
            index = input.indexOf(target, start)
        }

        result.append(input, start, inputLength)
        return result.toString()
    }

    /**
     * Line wrap a list of strings while preserving formatting.
     *
     * @param input      The input list.
     * @param lineLength The approximate length of each line.
     * @return The wrapped lines.
     */
    @JvmStatic
    fun lineWrap(
        input: List<String>,
        lineLength: Int
    ): List<String> = lineWrap(input, lineLength, true)

    /**
     * Line wrap a list of strings while preserving formatting.
     *
     * @param input          The input list.
     * @param lineLength     The approximate length of each line.
     * @param preserveMargin If the string has a margin, add it to the next line.
     * @return The wrapped lines.
     */
    @JvmStatic
    fun lineWrap(
        input: List<String>,
        lineLength: Int,
        preserveMargin: Boolean
    ): List<String> = input.flatMap { lineWrap(it, lineLength, preserveMargin) }

    /**
     * Line wrap a string while preserving formatting.
     *
     * @param input      The input string.
     * @param lineLength The approximate length of each line.
     * @return The wrapped lines.
     */
    @JvmStatic
    fun lineWrap(
        input: String,
        lineLength: Int
    ): List<String> = lineWrap(input, lineLength, true)

    /**
     * Line wrap a string while preserving formatting.
     *
     * The string is broken at the first whitespace character once the line has exceeded the given
     * length, so lines are approximately, not exactly, that long. Colours and decorations carry
     * over across the break. The returned lines are legacy strings.
     *
     * Implementation notes:
     * - `val letters = splitIntoLetters`: The component contains the text as its children, so the child components
     *   are accessed like this:
     *
     * @param input          The input string.
     * @param lineLength     The approximate length of each line.
     * @param preserveMargin If the string has a margin, add it to the start of each line.
     * @return The wrapped lines.
     */
    @JvmStatic
    fun lineWrap(
        input: String,
        lineLength: Int,
        preserveMargin: Boolean
    ): List<String> {
        val margin = if (preserveMargin) getMargin(input) else 0
        val space = Component.text(" ")

        val letters = splitIntoLetters(toComponent(input))

        val lines = ArrayList<Component>()
        val currentLine = ArrayList<TextComponent>()
        var isFirstLine = true

        for (letter in letters) {
            if (currentLine.size > lineLength && letter.content().isBlank()) {
                lines.add(Component.join(JoinConfiguration.noSeparators(), currentLine))
                currentLine.clear()
                isFirstLine = false
            } else {
                if (currentLine.isEmpty() && !isFirstLine && preserveMargin) {
                    repeat(margin) { currentLine.add(space) }
                }

                currentLine.add(letter)
            }
        }

        lines.add(Component.join(JoinConfiguration.noSeparators(), currentLine))

        return lines.mapTo(ArrayList()) { toLegacy(it) }
    }

    private fun splitIntoLetters(component: Component): List<TextComponent> {
        val children = listOf(component).filterIsInstance<TextComponent>() + component.children().map { it as TextComponent }

        return children.flatMap { child -> child.content().map { Component.text(it).mergeStyle(child) } }
    }

    /**
     * Get a string's margin.
     *
     * The margin is the index at which the trimmed content starts, i.e. the number of leading
     * whitespace characters.
     *
     * @param input The input string.
     * @return The margin.
     */
    @JvmStatic
    fun getMargin(input: String): Int = input.indexOf(input.trim())

    /**
     * Convert a string to title case.
     *
     * The string is split on single spaces; the first character of each word is upper-cased and
     * the rest of it lower-cased. The original spacing, including runs of consecutive spaces, is
     * preserved.
     *
     * @param string The string to convert.
     * @return The title-cased string.
     */
    @JvmStatic
    fun toTitleCase(string: String): String {
        if (string.isEmpty()) {
            return string
        }

        return string.split(" ").joinToString(" ") { word ->
            if (word.isEmpty()) word else word[0].uppercaseChar() + word.substring(1).lowercase()
        }
    }

    /**
     * Options for formatting.
     */
    enum class FormatOption {
        /**
         * Completely formatted: colour codes are translated and placeholders are resolved.
         */
        WITH_PLACEHOLDERS,

        /**
         * Completely formatted without placeholders: colour codes are translated, but placeholders
         * are left in the string untouched.
         */
        WITHOUT_PLACEHOLDERS
    }
}
