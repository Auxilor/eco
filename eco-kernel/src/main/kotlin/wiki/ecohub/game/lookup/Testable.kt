@file:JvmName("TestableExtensions")

package wiki.ecohub.game.lookup

import java.util.function.Predicate

/**
 * Interface for testing if any object matches another object.
 *
 * Extends [Predicate], where [test] delegates to
 * [matches].
 *
 * @param T The type of object.
 */
interface Testable<T> : Predicate<T> {
    /**
     * If object matches the test.
     *
     * @param other The other object, which may be null.
     * @return If matches.
     */
    fun matches(other: T?): Boolean

    override fun test(other: T): Boolean = this.matches(other)
}
