package wiki.ecohub.provider.discord

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Discord rejects a whole message whose footer has no text or whose author has no name, so those blocks are left out.
 */
class JsonUtilsTests {
    private fun json(footer: DiscordEmbedFooter? = null, author: DiscordEmbedAuthor? = null): String {
        val embed = DiscordEmbed(
            title = "Title",
            description = null,
            url = null,
            timestamp = null,
            color = null,
            footer = footer,
            image = null,
            thumbnail = null,
            author = author,
            fields = null
        )
        return JsonUtils.toJson(
            DiscordWebhookMessage(content = "Hello", username = null, avatarUrl = null, tts = null, embeds = listOf(embed))
        )
    }

    @Test
    fun `an icon-only footer is skipped`() {
        assertEquals(json(), json(footer = DiscordEmbedFooter(text = null, iconUrl = "https://example.com/a.png")))
    }

    @Test
    fun `an icon-only author is skipped`() {
        assertEquals(
            json(),
            json(author = DiscordEmbedAuthor(name = null, url = null, iconUrl = "https://example.com/a.png"))
        )
    }

    @Test
    fun `a footer with text is kept`() {
        assertEquals(
            """{"content":"Hello","embeds":[{"title":"Title","footer":{"text":"Foot","icon_url":"icon"}}]}""",
            json(footer = DiscordEmbedFooter(text = "Foot", iconUrl = "icon"))
        )
    }

    @Test
    fun `special characters are escaped`() {
        assertEquals("\\\"\\\\\\b\\f\\n\\r\\t\\u0001a", JsonUtils.escape("\"\\\b\u000C\n\r\t\u0001a"))
    }
}
