package wiki.ecohub.math

import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.math.expression.ExpressionEvaluator
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderParser
import wiki.ecohub.ui.text.fastToDoubleOrNull
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

internal class ExpressionCacheTests {

    private lateinit var parser: PlaceholderParser
    private val context = PlaceholderContext.EMPTY

    @BeforeEach
    fun setup() {
        parser = mockk(relaxed = true)
    }

    /** An evaluator with a long TTL, so caching is observable within a single test. */
    private fun cachingEvaluator() = ExpressionEvaluator(parser, TTL_MS)

    // ---------------------------------------------------------------------
    // Instrumentation
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("instrumentation counters start at zero")
    fun `instrumentation counters start`() {
        val evaluator = cachingEvaluator()
        assertEquals(0L, evaluator.cacheHits)
        assertEquals(0L, evaluator.cacheWrites)
    }

    @Test
    @DisplayName("instrumentation counters can be reset")
    fun `instrumentation counters can`() {
        val evaluator = cachingEvaluator()
        evaluator.evaluate(CACHEABLE, context)
        evaluator.evaluate(CACHEABLE, context)
        assertTrue(evaluator.cacheHits > 0L || evaluator.cacheWrites > 0L)
        evaluator.resetInstrumentation()
        assertEquals(0L, evaluator.cacheHits)
        assertEquals(0L, evaluator.cacheWrites)
    }

    // ---------------------------------------------------------------------
    // Correctness regressions. These fail against the pre-fix implementation.
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("placeholder value change within the TTL is not stale")
    fun `placeholder value change`() {
        val evaluator = cachingEvaluator()
        var current = "5"
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { placeholder -> if (placeholder == "%eco_level%") current else "0" }
        }

        assertEquals(10.0, evaluator.evaluate("%eco_level% * 2", context))
        current = "8"
        assertEquals(
            16.0,
            evaluator.evaluate("%eco_level% * 2", context),
            "A placeholder that changed within the TTL must not return a cached value"
        )
    }

    @Test
    @DisplayName("rand is not frozen within the TTL")
    fun `rand not frozen within TTL`() {
        val evaluator = cachingEvaluator()
        val results = (0 until 50).map { evaluator.evaluate("rand1000000", context) }.toSet()
        assertTrue(
            results.size > 1,
            "rand must produce more than one value within a TTL window, got $results"
        )
    }

    @Test
    @DisplayName("random is not frozen within the TTL")
    fun `random not frozen within TTL`() {
        val evaluator = cachingEvaluator()
        val results = (0 until 50).map { evaluator.evaluate("random(0, 1000000)", context) }.toSet()
        assertTrue(
            results.size > 1,
            "random must produce more than one value within a TTL window, got $results"
        )
    }

    @Test
    @DisplayName("non-deterministic expression with a placeholder is not frozen")
    fun `non-deterministic expression`() {
        val evaluator = cachingEvaluator()
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { "1000000" }
        }
        val results = (0 until 50).map { evaluator.evaluate("rand%eco_x%", context) }.toSet()
        assertTrue(results.size > 1, "Got $results")
    }

    // ---------------------------------------------------------------------
    // Branch selection
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("non-deterministic expression touches the cache in neither direction")
    fun `non-deterministic touches`() {
        val evaluator = cachingEvaluator()
        evaluator.evaluate("rand1000000", context)
        evaluator.evaluate("rand1000000", context)
        evaluator.evaluate("random(0, 1000000)", context)
        assertEquals(0L, evaluator.cacheHits, "Non-deterministic expressions must not read the cache")
        assertEquals(0L, evaluator.cacheWrites, "Non-deterministic expressions must not write the cache")
    }

    @Test
    @DisplayName("placeholder expression touches the cache in neither direction")
    fun `placeholder expression touches`() {
        val evaluator = cachingEvaluator()
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { "5" }
        }
        evaluator.evaluate("%eco_level% * 2", context)
        evaluator.evaluate("%eco_level% * 2", context)
        assertEquals(0L, evaluator.cacheHits, "Placeholder expressions must not read the cache")
        assertEquals(0L, evaluator.cacheWrites, "Placeholder expressions must not write the cache")
    }

    @Test
    @DisplayName("placeholder expression resolves on every call")
    fun `placeholder expression`() {
        val evaluator = cachingEvaluator()
        var calls = 0
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            calls++
            firstArg<Collection<String>>().map { "5" }
        }
        evaluator.evaluate("%eco_level% * 2", context)
        evaluator.evaluate("%eco_level% * 2", context)
        evaluator.evaluate("%eco_level% * 2", context)
        assertEquals(3, calls, "Placeholder resolution must happen on every call")
    }

    @Test
    @DisplayName("expression both placeholder-bearing and non-deterministic takes the bypass")
    fun `expression both`() {
        val evaluator = cachingEvaluator()
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { "1000000" }
        }
        val results = (0 until 50).map { evaluator.evaluate("rand%eco_x%", context) }.toSet()
        assertTrue(results.size > 1, "Got $results")
        assertEquals(0L, evaluator.cacheHits)
        assertEquals(0L, evaluator.cacheWrites)
    }

    // ---------------------------------------------------------------------
    // Preserving the branch that was always correct.
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("placeholder-free deterministic expression hits the cache")
    fun `placeholder-free deterministic`() {
        val evaluator = cachingEvaluator()
        assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))
        assertEquals(0L, evaluator.cacheHits, "First call is a miss")
        assertEquals(1L, evaluator.cacheWrites, "First call writes")

        assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))
        assertEquals(1L, evaluator.cacheHits, "Second call must hit")
        assertEquals(1L, evaluator.cacheWrites, "Second call must not re-write")

        assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))
        assertEquals(2L, evaluator.cacheHits)
        assertEquals(1L, evaluator.cacheWrites)
    }

    @Test
    @DisplayName("cache misses after the TTL expires")
    fun `cache misses after TTL expires`() {
        val evaluator = ExpressionEvaluator(parser, 50L)
        assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))
        assertEquals(1L, evaluator.cacheWrites)

        Thread.sleep(200L)

        assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))
        assertEquals(0L, evaluator.cacheHits, "Entry must have expired")
        assertEquals(2L, evaluator.cacheWrites, "Expired entry must be rewritten")
    }

    @Test
    @DisplayName("different expressions get different keys")
    fun `different expressions get`() {
        val evaluator = cachingEvaluator()
        assertEquals(4.0, evaluator.evaluate("min(1, 2) + 3", context))
        assertEquals(9.0, evaluator.evaluate("min(4, 5) + 5", context))
        assertEquals(0L, evaluator.cacheHits, "Distinct expressions must not collide")
        assertEquals(2L, evaluator.cacheWrites)
    }

    @Test
    fun `hash collisions don't share`() {
        val evaluator = cachingEvaluator()

        assertEquals(2.0, evaluator.evaluate("1 + 1", contextOf(UUID(0L, 1000L))))
        assertEquals(3.0, evaluator.evaluate("1 + 2", contextOf(UUID(0L, 969L))))
    }

    @Test
    fun `bare signs are not numbers`() {
        assertNull("-".fastToDoubleOrNull())
        assertNull(".".fastToDoubleOrNull())
        assertNull("-.".fastToDoubleOrNull())
        assertEquals(-0.5, "-.5".fastToDoubleOrNull())
    }

    private fun contextOf(uuid: UUID): PlaceholderContext {
        val player = mockk<Player>()
        every { player.uniqueId } returns uuid
        return PlaceholderContext(player)
    }

    @Test
    @DisplayName("bare numeric strings short-circuit ahead of every branch")
    fun `bare numeric strings`() {
        val evaluator = cachingEvaluator()
        assertEquals(42.0, evaluator.evaluate("42", context))
        assertEquals(-1.5, evaluator.evaluate("-1.5", context))
        assertEquals(0L, evaluator.cacheHits)
        assertEquals(0L, evaluator.cacheWrites)
    }

    @Test
    @DisplayName("invalid expression still returns null")
    fun `invalid expression returns`() {
        val evaluator = cachingEvaluator()
        assertNull(evaluator.evaluate("* 5", context))
        assertNull(evaluator.evaluate("(", context))
    }

    @Test
    @DisplayName("non-finite result still returns null and is not cached")
    fun `non-finite result returns null`() {
        val evaluator = cachingEvaluator()
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { "0" }
        }
        assertNull(evaluator.evaluate("1 / %eco_x%", context))
        assertEquals(0L, evaluator.cacheWrites)
    }

    // ---------------------------------------------------------------------
    // Concurrency. These assert on values only - the counters are non-atomic
    // by design, so they are never asserted on from multiple threads.
    // ---------------------------------------------------------------------

    /**
     * Implementation notes:
     * - `assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))`: Branch 3: placeholder-free, deterministic, cached.
     * - `assertEquals(14.0, evaluator.evaluate("%eco_level% * 2", context))`: Branch 2: placeholder-bearing, uncached.
     * - `val r = evaluator.evaluate("rand1000000", context)`: Branch 1: non-deterministic, uncached.
     */
    @Test
    @DisplayName("concurrent evaluation across all three branches stays correct")
    fun `concurrent evaluation across`() {
        val evaluator = cachingEvaluator()
        every { parser.parseIndividualPlaceholders(any(), context) } answers {
            firstArg<Collection<String>>().map { "7" }
        }

        val pool = Executors.newFixedThreadPool(THREADS)
        try {
            val tasks = (0 until THREADS).map {
                Callable {
                    repeat(ITERATIONS) {
                        assertEquals(4.0, evaluator.evaluate(CACHEABLE, context))
                        assertEquals(9.0, evaluator.evaluate("min(4, 5) + 5", context))

                        assertEquals(14.0, evaluator.evaluate("%eco_level% * 2", context))

                        val result = checkNotNull(evaluator.evaluate("rand1000000", context))
                        assertTrue(result in 0.0..1_000_000.0, "Got $result")
                    }
                    true
                }
            }
            for (future in pool.invokeAll(tasks)) {
                assertTrue(future.get())
            }
        } finally {
            pool.shutdown()
            assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS))
        }
    }

    @Test
    @DisplayName("concurrent non-deterministic evaluation still varies")
    fun `concurrent non-deterministic`() {
        val evaluator = cachingEvaluator()
        val results = ConcurrentHashMap.newKeySet<Double>()

        val pool = Executors.newFixedThreadPool(THREADS)
        try {
            val tasks = (0 until THREADS).map {
                Callable {
                    repeat(ITERATIONS) {
                        evaluator.evaluate("rand1000000", context)?.let { result -> results.add(result) }
                    }
                    true
                }
            }
            for (future in pool.invokeAll(tasks)) {
                assertTrue(future.get())
            }
        } finally {
            pool.shutdown()
            assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS))
        }

        assertTrue(results.size > 1, "Concurrent rand must still vary, got ${results.size} values")
    }

    companion object {
        private const val TTL_MS = 60_000L
        private const val THREADS = 8
        private const val ITERATIONS = 200

        /**
         * Placeholder-free, deterministic, and NOT constant-folded: `min` is a FunctionCall, and
         * ShuntingYard folds only binary operations over literals and constants.
         */
        private const val CACHEABLE = "min(1, 2) + 3"
    }
}
