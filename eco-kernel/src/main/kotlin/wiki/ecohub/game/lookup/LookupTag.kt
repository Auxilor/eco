package wiki.ecohub.game.lookup

/**
 * A tag that can be looked up with `#identifier`, matching a group of things that share a common trait.
 *
 * @param T The testable the tag resolves to.
 */
interface LookupTag<T : Testable<*>> {
    /**
     * Get the identifier of the tag.
     *
     * @return The identifier.
     */
    fun getIdentifier(): String

    /**
     * Convert this tag to a testable.
     *
     * @return The testable.
     */
    fun toTestable(): T
}
