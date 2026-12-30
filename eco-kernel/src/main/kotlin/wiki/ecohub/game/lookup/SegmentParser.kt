package wiki.ecohub.game.lookup

import wiki.ecohub.ui.text.StringUtils
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Parse a key into segments.
 *
 * A segment parser splits a lookup key around a pattern (for example `and` or
 * `or`), parses each segment with the [LookupHandler], and combines the
 * results. Parsers must be registered with [register] to be used by
 * [LookupHandler.parseKey].
 *
 * @param pattern The pattern.
 */
abstract class SegmentParser protected constructor(
    /**
     * The pattern to split keys on.
     */
    private val pattern: String
) {
    /**
     * Register the parser.
     *
     * @return This parser, for chaining.
     */
    open fun register(): SegmentParser {
        REGISTERED.add(this)
        return this
    }

    /**
     * Try parse segments from key.
     *
     * Only splits if the key contains the pattern surrounded by spaces.
     *
     * @param T       The object type.
     * @param key     The key.
     * @param handler The handler.
     * @return Null if no segments were found, or the object generated from the segments.
     */
    open fun <T : Testable<*>> parse(
        key: String,
        handler: LookupHandler<T>
    ): T? {
        if (!key.contains(" $pattern ")) {
            return null
        }

        val segments = StringUtils.splitAround(input = key, separator = pattern)

        return handleSegments(segments, handler)
    }

    /**
     * Handle segments from key.
     *
     * @param T        The object type.
     * @param segments The key segments.
     * @param handler  The handler.
     * @return The object generated from the segments.
     */
    protected abstract fun <T : Testable<*>> handleSegments(
        segments: Array<out String>,
        handler: LookupHandler<T>
    ): T

    /**
     * The registry of segment parsers.
     */
    companion object {
        /**
         * All registered segment parsers.
         */
        private val REGISTERED: MutableList<SegmentParser> = CopyOnWriteArrayList()

        /**
         * Get all registered segment parsers.
         *
         * @return A copy of all registered parsers.
         */
        @JvmStatic
        fun values(): Collection<SegmentParser> = ArrayList(REGISTERED)
    }
}
