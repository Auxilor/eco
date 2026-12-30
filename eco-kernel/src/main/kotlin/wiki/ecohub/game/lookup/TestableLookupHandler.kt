package wiki.ecohub.game.lookup

import java.util.function.Function
import java.util.function.Predicate
import java.util.function.Supplier

/**
 * Handle lookup strings for testables with an empty failsafe and a grouped join.
 *
 * @param T The type of testable handled.
 * @param parser   The parser.
 * @param emptyTest  Whether a testable is the empty failsafe.
 * @param failsafe The empty failsafe.
 * @param group    Join several testables into one.
 */
open class TestableLookupHandler<T : Testable<*>>(
    private val parser: Function<Array<String>, T>,
    private val emptyTest: Predicate<T>,
    private val failsafe: Supplier<T>,
    private val group: Function<Collection<T>, T>
) : LookupHandler<T> {
    override fun parse(args: Array<String>): T = parser.apply(args)

    override fun validate(`object`: T): Boolean = !emptyTest.test(`object`)

    override fun getFailsafe(): T = failsafe.get()

    override fun join(options: Collection<T>): T = group.apply(options)
}
