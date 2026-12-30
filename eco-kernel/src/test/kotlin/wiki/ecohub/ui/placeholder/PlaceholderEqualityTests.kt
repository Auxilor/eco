package wiki.ecohub.ui.placeholder

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import wiki.ecohub.config.ConfigYml
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.type.DynamicInjectablePlaceholder
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholderTemplate
import wiki.ecohub.ui.placeholder.type.SimpleInjectablePlaceholder
import wiki.ecohub.ui.placeholder.type.SimplePlaceholder
import java.util.regex.Pattern

internal class PlaceholderEqualityTests {
    companion object {
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            val configYml = mockk<ConfigYml>()
            every { configYml.getInt("literal-cache-ttl") } returns 10

            val ecoPlugin = mockk<EcoPlugin>()
            every { ecoPlugin.configYml } returns configYml

            val eco = mockk<Eco>()
            every { eco.getEcoPlugin() } returns ecoPlugin

            mockkObject(Eco)
            every { Eco.get() } returns eco
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private val plugin = mockk<EcoPlugin>()
    private val pattern = Pattern.compile("core_[a-z]+")
    private val otherPattern = Pattern.compile("other")

    private fun simple(id: String) = object : SimplePlaceholder(plugin, id) {
        override fun getValue(args: String, context: PlaceholderContext): String = "value of $args"
    }

    private fun template(pattern: Pattern) = object : DynamicPlaceholderTemplate(plugin, pattern) {
        override fun getValue(args: String, context: PlaceholderContext): String = args
    }

    private fun simpleInjectable(id: String) = object : SimpleInjectablePlaceholder(id) {
        override fun getValue(args: String, context: PlaceholderContext): String = args
    }

    private fun dynamicInjectable(pattern: Pattern) = object : DynamicInjectablePlaceholder(pattern) {
        override fun getValue(args: String, context: PlaceholderContext): String = args
    }

    private fun assertIdentity(first: Any, same: Any, other: Any) {
        assertEquals(first, first)
        assertEquals(first, same)
        assertEquals(first.hashCode(), same.hashCode())
        assertNotEquals(first, other)
        assertNotEquals(first, "text")
    }

    @Test
    fun `simple ones match by id`() {
        assertIdentity(first = simple("core"), same = simple("core"), other = simple("other"))
        assertTrue("core" in simple("core").toString())
    }

    @Test
    fun `simple ones translate`() {
        assertEquals(
            "a value of core b",
            simple("core").tryTranslateQuickly("a %core% b", PlaceholderContext.EMPTY)
        )
    }

    @Test
    fun `templates match by pattern`() {
        assertIdentity(
            first = template(pattern),
            same = template(pattern),
            other = template(otherPattern)
        )
        assertTrue(pattern.pattern() in template(pattern).toString())
    }

    @Test
    fun `injectables match by id`() {
        assertIdentity(
            first = simpleInjectable("core"),
            same = simpleInjectable("core"),
            other = simpleInjectable("other")
        )
        assertTrue("core" in simpleInjectable("core").toString())
    }

    @Test
    fun `patterned injectables match`() {
        assertIdentity(
            first = dynamicInjectable(pattern),
            same = dynamicInjectable(pattern),
            other = dynamicInjectable(otherPattern)
        )
        assertTrue(pattern.pattern() in dynamicInjectable(pattern).toString())
    }
}
