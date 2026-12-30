package wiki.ecohub.game.entity.lookup


/**
 * An argument parser should generate the predicate as well
 * as modify the Entity for [TestableEntity.spawn].
 */
fun interface EntityArgParser {
    /**
     * Parse the arguments.
     *
     * @param args The arguments.
     * @return The parse result, or null if the arguments are not applicable to this parser.
     */
    fun parseArguments(args: Array<out String>): EntityArgParseResult?
}
