package wiki.ecohub.lang

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import wiki.ecohub.config.ConfigType
import wiki.ecohub.config.section.EcoConfigSection
import wiki.ecohub.config.toMap

class ShippedLanguagesTests {
    private fun read(language: String) = EcoConfigSection(
        ConfigType.YAML,
        ConfigType.YAML.toMap(javaClass.getResource("/lang/$language.yml")!!.readText())
    )

    private val english = read("english")

    @ParameterizedTest
    @ValueSource(
        strings = [
            "german", "spanish", "french", "italian", "polish",
            "brazilian_portuguese", "russian", "turkish", "simplified_chinese"
        ]
    )
    fun `languages have every key`(language: String) {
        assertEquals(english.getKeys(true).sorted(), read(language).getKeys(true).sorted())
    }
}
