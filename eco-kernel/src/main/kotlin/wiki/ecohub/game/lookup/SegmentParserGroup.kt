package wiki.ecohub.game.lookup

/**
 * Parses `a||b` lookups into a group matching any valid option. Falls back to the failsafe if none are valid.
 */
object SegmentParserGroup : SegmentParser("||") {
    override fun <T : Testable<*>> handleSegments(segments: Array<out String>, handler: LookupHandler<T>): T {
        val possibleOptions = mutableListOf<T>()

        for (option in segments) {
            val lookup = handler.parseKey(option)
            if (handler.validate(lookup)) {
                possibleOptions.add(lookup)
            }
        }

        if (possibleOptions.isEmpty()) {
            return handler.getFailsafe()
        }

        return handler.join(possibleOptions)
    }
}
