package wiki.ecohub.core

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import net.kyori.adventure.text.minimessage.MiniMessage
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import wiki.ecohub.ui.text.StringUtils

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RichFormatParityTests {
    @BeforeAll
    fun mockEco() {
        val eco = mockk<Eco>(relaxed = true)
        every { eco.formatMiniMessage(any()) } answers {
            val message = firstArg<String>().replace(oldChar = '§', newChar = '&')
            runCatching { StringUtils.toLegacy(MiniMessage.miniMessage().deserialize(message)) }.getOrDefault(message)
        }

        mockkObject(Eco)
        every { Eco.get() } returns eco
    }

    @AfterAll
    fun unmockEco() {
        unmockkObject(Eco)
    }

    fun corpus(): List<String> =
        javaClass.getResourceAsStream("/format-corpus.txt")!!
            .bufferedReader()
            .readLines()
            .filter { it.isNotBlank() }

    @ParameterizedTest
    @MethodSource("corpus")
    @DisplayName("rich formatting renders the same as legacy formatting")
    fun `rich formatting renders same`(line: String) {
        assertEquals(
            StringUtils.toLegacy(StringUtils.toComponent(StringUtils.format(line, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS))),
            StringUtils.toLegacy(StringUtils.formatToRichComponent(line))
        )
    }
}
