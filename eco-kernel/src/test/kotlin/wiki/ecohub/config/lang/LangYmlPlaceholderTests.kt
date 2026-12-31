package wiki.ecohub.config.lang

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.provider.ExternalPlaceholderService
import wiki.ecohub.ui.text.StringUtils.FormatOption

internal class LangYmlPlaceholderTests {
    private val lang = mockk<LangYml> {
        every { getPrefix() } answers { callOriginal() }
        every { getNoPermission() } answers { callOriginal() }
        every { getMessage(any(), any()) } answers { callOriginal() }
        every { getFormattedString(LangYml.KEY_PREFIX) } returns "%example_empty%Eco "
        every { getFormattedString(LangYml.KEY_NO_PERMISSION) } returns "No%example_empty%"
        every { getFormattedString("messages.test") } returns "Test%example_empty%"
        every { getFormattedString("messages.test", FormatOption.WITHOUT_PLACEHOLDERS) } returns "Test%example_empty%"
    }

    @BeforeEach
    fun mockProviders() {
        mockkObject(ExternalPlaceholderService)
        every { ExternalPlaceholderService.translate(any(), null) } answers {
            firstArg<String>().replace(oldValue = "%example_empty%", newValue = "")
        }
    }

    @AfterEach
    fun unmockProviders() {
        unmockkObject(ExternalPlaceholderService)
    }

    @Test
    fun `messages drop empty values`() {
        assertEquals("Eco No", lang.getNoPermission())
        assertEquals("Eco Test", lang.getMessage("test", FormatOption.WITH_PLACEHOLDERS))
    }

    @Test
    fun `raw messages keep placeholders`() {
        assertEquals("Eco Test%example_empty%", lang.getMessage("test", FormatOption.WITHOUT_PLACEHOLDERS))
    }
}
