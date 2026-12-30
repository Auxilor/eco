package wiki.ecohub.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.config.section.getStrings

class SingularPluralTests {
    private fun config(values: Map<String, Any>): Config = EcoConfigSection(ConfigType.YAML, values)

    @Test
    fun `singular key as list`() {
        val strings = config(mapOf("enchant" to listOf("sharpness:1-5", "unbreaking:1-3")))
            .getStrings(pluralPath = "enchants", singularPath = "enchant")

        assertEquals(listOf("sharpness:1-5", "unbreaking:1-3"), strings)
    }

    @Test
    fun `singular key as string`() {
        assertEquals(
            listOf("sharpness:1-5"),
            config(mapOf("enchant" to "sharpness:1-5")).getStrings(pluralPath = "enchants", singularPath = "enchant")
        )
    }

    @Test
    fun `plural key as list`() {
        assertEquals(
            listOf("sharpness", "unbreaking", ""),
            config(mapOf("enchants" to listOf("sharpness", "unbreaking")))
                .getStrings(pluralPath = "enchants", singularPath = "enchant")
        )
    }

    @Test
    fun `both keys set`() {
        val strings = config(mapOf("enchants" to listOf("sharpness"), "enchant" to listOf("unbreaking", "mending")))
            .getStrings(pluralPath = "enchants", singularPath = "enchant")

        assertEquals(listOf("sharpness", "unbreaking", "mending"), strings)
    }
}
