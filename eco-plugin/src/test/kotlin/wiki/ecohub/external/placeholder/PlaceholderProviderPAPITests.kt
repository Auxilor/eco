package wiki.ecohub.external.placeholder

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import me.clip.placeholderapi.PlaceholderAPI
import me.clip.placeholderapi.expansion.PlaceholderExpansion
import me.clip.placeholderapi.replacer.CharsReplacer
import me.clip.placeholderapi.replacer.Replacer
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

internal class PlaceholderProviderPAPITests {
    private val provider = PlaceholderProviderPAPI()
    private val replacer = CharsReplacer(Replacer.Closure.PERCENT)
    private val expansion = mockk<PlaceholderExpansion>()

    @BeforeEach
    fun mockPlaceholderAPI() {
        mockkStatic(PlaceholderAPI::class)
        every { expansion.onRequest(any(), any()) } answers {
            when (secondArg<String>()) {
                "hello world" -> "Hi"
                "empty" -> ""
                else -> null
            }
        }
        every { PlaceholderAPI.setPlaceholders(any<OfflinePlayer>(), any<String>()) } answers { replace(secondArg()) }
        every { PlaceholderAPI.setPlaceholders(any<Player>(), any<String>()) } answers { replace(secondArg()) }
        every { PlaceholderAPI.setPlaceholders(null as Player?, any<String>()) } answers { replace(secondArg()) }
    }

    @AfterEach
    fun unmockPlaceholderAPI() {
        unmockkStatic(PlaceholderAPI::class)
    }

    private fun replace(text: String): String = replacer.apply(text, null) { name -> expansion.takeIf { name == "example" } }

    @Test
    fun `parameters can have spaces`() {
        assertEquals("100% Hi", provider.translateKeepingEmpty("100% %example_hello world%"))
    }

    @Test
    fun `empty values are kept`() {
        assertEquals("Hi %example_empty%", provider.translateKeepingEmpty("%example_hello world% %example_empty%"))
    }

    @Test
    fun `final text drops empty values`() {
        assertEquals("Hi ", provider.translate("%example_hello world% %example_empty%", null))
    }

    @Test
    fun `unknown values are kept`() {
        val text = "50% %example_other% %none_a b% %%"

        assertEquals(text, provider.translateKeepingEmpty(text))
        assertEquals(text, provider.translate(text, null))
    }
}
