package wiki.ecohub.core.plugin

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@Suppress("DEPRECATION")
class PluginPropsTests {
    private fun props(): PluginProps =
        PluginProps.createSimple(resourceId = 1, bStatsId = 2, proxyPackage = "core.proxy", color = "&a")

    @Test
    fun `simple props are complete`() {
        val props = props()
        props.validate()

        assertEquals(1, props.resourceId)
        assertEquals(2, props.bStatsId)
        assertEquals("core.proxy", props.proxyPackage)
        assertEquals("&a", props.color)
    }

    @Test
    fun `props carry an environment`() {
        val props = props()
        props.setEnvironmentVariable(name = "core", value = "value")

        assertEquals("value", props.getEnvironmentVariable("core"))
        assertNull(props.getEnvironmentVariable("other"))
    }

    @Test
    fun `reflective reload is kept`() {
        val props = props()
        assertFalse(props.isUsingReflectiveReload())
        props.setUsesReflectiveReload(true)
        assertTrue(props.isUsingReflectiveReload())
    }

    @Test
    fun `parsers read their own source`() {
        val parser = object : PluginProps.PropsParser<StringBuilder> {
            override fun parseFrom(source: StringBuilder): PluginProps =
                getBlankProps().apply { color = source.toString() }
        }
        PluginProps.registerParser(StringBuilder::class.java, parser)

        assertTrue(PluginProps.hasParserFor(StringBuilder::class.java))
        assertFalse(PluginProps.hasParserFor(PluginPropsTests::class.java))
        val parsed = PluginProps.parse(StringBuilder("&b"), StringBuilder::class.java)
        assertEquals("&b", parsed.color)
        assertThrows(IllegalStateException::class.java) { parsed.validate() }
        assertThrows(IllegalArgumentException::class.java) { PluginProps.parse(this, PluginPropsTests::class.java) }
    }
}
