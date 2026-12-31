package wiki.ecohub.core.plugin

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigType
import wiki.ecohub.core.Eco

class EcoPropsParserTests {
    @AfterEach
    fun unmockEco() {
        unmockkObject(Eco)
    }

    private fun optionsOf(yml: String): Map<*, *> {
        val eco = mockk<Eco>()
        val values = mutableMapOf<String, Any?>()
        every { eco.createConfig(any<Map<String, Any?>>(), ConfigType.YAML) } answers {
            values.putAll(firstArg())
            mockk()
        }
        mockkObject(Eco)
        every { Eco.get() } returns eco
        readEcoConfig(yml.byteInputStream())
        return checkNotNull(values["options"]) as Map<*, *>
    }

    private fun propsWith(ecoHubId: String?, migrateAllKeys: String? = null): PluginProps {
        val config = mockk<Config> {
            every { has("options") } returns false
            every { getSubsections("environment") } returns emptyList()
            every { getIntOrNull(any()) } returns null
            every { getStringOrNull(any()) } returns null
            every { getStringOrNull("ecohub-id") } returns ecoHubId
            every { getStringOrNull("migrate-all-keys") } returns migrateAllKeys
        }
        return EcoPropsParser.parseFrom(config).apply { validate() }
    }

    @Test
    fun `eco yml holds the ecohub id`() {
        assertEquals("ecoitems", optionsOf("options:\n  ecohub-id: ecoitems")["ecohub-id"])
        assertEquals("ecoitems", optionsOf("ecohub-id: ecoitems")["ecohub-id"])
    }

    @Test
    fun `the ecohub id is optional`() {
        assertEquals("ecoitems", propsWith("ecoitems").ecoHubId)
        assertNull(propsWith(null).ecoHubId)
        assertNull(propsWith("").ecoHubId)
    }

    @Test
    fun `migrating all keys is opt in`() {
        assertEquals("true", optionsOf("options:\n  migrate-all-keys: true")["migrate-all-keys"])
        assertTrue(propsWith(ecoHubId = null, migrateAllKeys = "true").migratesAllKeys)
        assertFalse(propsWith(ecoHubId = null).migratesAllKeys)
    }
}
