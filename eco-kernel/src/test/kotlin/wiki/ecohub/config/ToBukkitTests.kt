package wiki.ecohub.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.config.section.EcoConfigSection

class ToBukkitTests {
    @Test
    fun `nested sections are kept`() {
        val config = EcoConfigSection(
            ConfigType.YAML,
            mapOf(
                "top" to 1,
                "outer" to mapOf("inner" to mapOf("value" to "found")),
                "list" to listOf(mapOf("name" to "first"))
            )
        )

        val bukkit = config.toBukkit()

        assertEquals(1, bukkit.getInt("top"))
        assertEquals("found", bukkit.getString("outer.inner.value"))
        assertEquals(listOf(mapOf("name" to "first")), bukkit.getMapList("list"))
        assertEquals(setOf("top", "outer", "outer.inner", "outer.inner.value", "list"), bukkit.getKeys(true))
    }
}
