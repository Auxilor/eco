package wiki.ecohub.game.lookup

/**
 * Parses `a?b` lookups into the first valid option. Falls back to the failsafe if none are valid.
 */
object SegmentParserUseIfPresent : SegmentParser("?") {
    override fun <T : Testable<*>> handleSegments(segments: Array<out String>, handler: LookupHandler<T>): T {
        for (option in segments) {
            val lookup = handler.parseKey(option)
            if (handler.validate(lookup)) {
                return lookup
            }
        }

        return handler.getFailsafe()
    }
}
