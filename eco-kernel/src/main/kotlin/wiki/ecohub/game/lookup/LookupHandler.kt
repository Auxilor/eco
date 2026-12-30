package wiki.ecohub.game.lookup

import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.ui.text.StringUtils

/**
 * Handle lookups, used in [Entities] and [Items].
 *
 * @param T The type of testable object, eg [TestableItem].
 */
interface LookupHandler<T : Testable<*>> {
    /**
     * Parse lookup string completely.
     *
     * You shouldn't override this method unless you're doing something
     * technically interesting or weird. This is the entry point for all
     * lookup parsers, [parse] is to specify implementation-specific
     * parsing.
     *
     * Every registered [SegmentParser] is tried first; if none of them match, the
     * key is tokenised and handed to [parse].
     *
     * @param key The key.
     * @return The object, or the failsafe if the key could not be parsed.
     */
    fun parseKey(key: String): T {
        val parsers = SegmentParser.values()

        for (parser in parsers) {
            val generated = parser.parse(key, this)

            if (generated != null) {
                return generated
            }
        }

        val args = StringUtils.parseTokens(key)

        return this.parse(args)
    }

    /**
     * Parse arguments to an object.
     *
     * @param args The arguments.
     * @return The object, or the failsafe if the arguments could not be parsed.
     */
    fun parse(args: Array<String>): T

    /**
     * Validate an object.
     *
     * Should return false for the failsafe object.
     *
     * @param object The object.
     * @return If validated.
     */
    fun validate(`object`: T): Boolean

    /**
     * Get the failsafe object.
     *
     * A failsafe object should never pass validate(), as this will
     * cause issues with segment parsers. See [TestableLookupHandler] and
     * [EmptyTestableItem] for examples.
     *
     * @return The failsafe.
     */
    fun getFailsafe(): T

    /**
     * Join several options together.
     *
     * @param options The options.
     * @return The joined object.
     */
    fun join(options: Collection<T>): T
}
