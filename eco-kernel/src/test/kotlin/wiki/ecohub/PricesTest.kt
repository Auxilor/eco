package wiki.ecohub

import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.core.price.Prices
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier

class PricesTest {
    /** Sentinel price carrying the tag of the factory that produced it. All Price methods are default. */
    private class TaggedPrice(val tag: Int) : Price

    private class TestFactory(private val name: String, private val tag: Int) : PriceFactory {
        override fun getNames(): List<String> = listOf(name)

        override fun create(
            baseContext: PlaceholderContext,
            function: PlaceholderContextSupplier<Double>
        ): Price = TaggedPrice(tag)
    }

    /**
     * Implementation notes:
     * - `Prices.unregisterPriceFactory(first)`: Simulate reload: drop the old factory, register a brand-new instance under the same name.
     */
    @Test
    @DisplayName("unregister allows reregistration with new instance")
    fun `unregister allows`() {
        val first = TestFactory("reloadcur", 1)
        Prices.registerPriceFactory(first)

        Prices.unregisterPriceFactory(first)
        val second = TestFactory("reloadcur", 2)

        assertDoesNotThrow { Prices.registerPriceFactory(second) }

        val created = Prices.create(expression = "0", priceName = "reloadcur")
        assertInstanceOf(TaggedPrice::class.java, created)
        assertEquals(2, (created as TaggedPrice).tag)
    }

    /**
     * Implementation notes:
     * - `val other = TestFactory("sharedname", 2)`: A different instance must NOT be able to evict the real owner.
     */
    @Test
    @DisplayName("unregister by instance is no op when name owned by different factory")
    fun `unregister by instance no op`() {
        val owner = TestFactory("sharedname", 1)
        Prices.registerPriceFactory(owner)

        val other = TestFactory("sharedname", 2)
        Prices.unregisterPriceFactory(other)

        val created = Prices.create(expression = "0", priceName = "sharedname")
        assertInstanceOf(TaggedPrice::class.java, created)
        assertEquals(1, (created as TaggedPrice).tag)
    }

    @Test
    @DisplayName("default factory is overridden by later registration")
    fun `default factory overridden by`() {
        val builtIn = TestFactory("defaultcur", 1)
        Prices.registerDefaultPriceFactory(builtIn)

        val fromPlugin = TestFactory("defaultcur", 2)
        assertDoesNotThrow { Prices.registerPriceFactory(fromPlugin) }

        val created = Prices.create(expression = "0", priceName = "defaultcur")
        assertInstanceOf(TaggedPrice::class.java, created)
        assertEquals(2, (created as TaggedPrice).tag)
    }

    @Test
    @DisplayName("name taken over from default is no longer overridable")
    fun `name taken over from default`() {
        Prices.registerDefaultPriceFactory(TestFactory("takenovercur", 1))
        Prices.registerPriceFactory(TestFactory("takenovercur", 2))

        assertThrows(IllegalStateException::class.java) {
            Prices.registerPriceFactory(TestFactory("takenovercur", 3))
        }
    }

    @Test
    @DisplayName("default does not override existing factory")
    fun `default does not override`() {
        Prices.registerPriceFactory(TestFactory("claimedcur", 1))
        Prices.registerDefaultPriceFactory(TestFactory("claimedcur", 2))

        val created = Prices.create(expression = "0", priceName = "claimedcur")
        assertInstanceOf(TaggedPrice::class.java, created)
        assertEquals(1, (created as TaggedPrice).tag)
    }

    @Test
    fun clashingFactoryStillThrows() {
        Prices.registerPriceFactory(TestFactory("clashcur", 1))

        assertThrows(IllegalStateException::class.java) {
            Prices.registerPriceFactory(TestFactory("clashcur", 2))
        }
    }
}
