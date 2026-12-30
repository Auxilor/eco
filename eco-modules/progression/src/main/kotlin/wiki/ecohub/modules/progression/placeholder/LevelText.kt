package wiki.ecohub.modules.progression.placeholder

import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.evaluateExpression
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Logger
import wiki.ecohub.modules.progression.curve.LevelCurve

/**
 * Logs a level whose XP requirement cannot be used once, rather than on every XP gain that
 * reaches it.
 *
 * @param logger The logger.
 * @param message The warning for a level.
 */
class BrokenLevelWarnings(
    private val logger: Logger,
    private val message: (level: Int) -> String
) {
    private val warned = ConcurrentHashMap.newKeySet<Int>()

    /**
     * Log the warning for [level], unless it has been logged before.
     *
     * @param level The level.
     */
    fun warnOnce(level: Int) {
        if (warned.add(level)) {
            logger.warning(message(level))
        }
    }
}

/**
 * The XP needed to reach [level] as text, or [plugin]'s `infinity` lang message when the level
 * cannot be reached.
 *
 * @param level The level.
 * @param plugin The plugin whose lang.yml has the `infinity` message.
 * @return The text.
 */
fun LevelCurve.formatXpToReach(level: Int, plugin: EcoPlugin): String {
    val required = xpToReach(level)

    return if (required.isInfinite()) {
        plugin.langYml.getFormattedString("infinity")
    } else {
        required.toNiceString()
    }
}

/**
 * The strings at `path.<key>` for the highest whole number key at or below [level], or at
 * `path.1` when there is none, so a section keyed by level applies each entry until the next.
 *
 * @param path The section keyed by level.
 * @param level The level.
 * @return The strings.
 */
fun Config.getStringsForLevel(path: String, level: Int): List<String> {
    val key = getSubsection(path)
        .getKeys(false)
        .mapNotNull { it.toIntOrNull() }
        .filter { it <= level }
        .maxOrNull()
        ?: 1

    return getStrings("$path.$key")
}

/**
 * The `level-placeholders` of a levelled config: each entry's `%<id>%` is replaced by its `value`
 * expression, evaluated with `%level%` set to the level.
 *
 * @param config The config holding the list.
 * @param path The path of the list.
 */
class LevelPlaceholders(config: Config, path: String = "level-placeholders") {
    private val placeholders = config.getSubsections(path).map { it.getString("id") to it.getString("value") }

    /**
     * Replace every level placeholder in [text] with its value at [level].
     *
     * @param text The text.
     * @param level The level.
     * @return The text with the placeholders replaced.
     */
    fun format(text: String, level: Int): String =
        placeholders.fold(text) { result, (id, expression) ->
            result.replace(
                oldValue = "%$id%",
                newValue = evaluateExpression(expression.replace(oldValue = "%level%", newValue = level.toString()))
                    .toNiceString()
            )
        }
}
