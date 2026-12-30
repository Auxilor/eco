package wiki.ecohub.provider.discord

private const val FIRST_PRINTABLE = 0x20
private const val HEX_RADIX = 16
private const val UNICODE_DIGITS = 4

/**
 * Minimal JSON writing for Discord webhook payloads.
 */
object JsonUtils {
    /**
     * Escape a string for use inside a JSON string literal.
     *
     * @param s The string.
     * @return The escaped string, without surrounding quotes.
     */
    fun escape(s: String): String {
        val sb = StringBuilder()
        for (ch in s) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(if (ch.code < FIRST_PRINTABLE) unicodeEscape(ch) else ch)
            }
        }
        return sb.toString()
    }

    private fun unicodeEscape(character: Char): String =
        "\\u" + character.code.toString(HEX_RADIX).padStart(UNICODE_DIGITS, '0')

    /**
     * Serialize a webhook message to JSON, leaving out null fields.
     *
     * A footer without text and an author without a name are left out too, as Discord rejects them.
     *
     * @param message The message.
     * @return The JSON.
     */
    fun toJson(message: DiscordWebhookMessage): String {
        return jsonObject(
            jsonString(name = "content", value = message.content),
            jsonString(name = "username", value = message.username),
            jsonString(name = "avatar_url", value = message.avatarUrl),
            message.tts?.let { "\"tts\":$it" },
            message.embeds?.let { embeds -> "\"embeds\":[${embeds.joinToString(",") { embedToJson(it) }}]" }
        )
    }

    private fun embedToJson(embed: DiscordEmbed): String = jsonObject(
        jsonString(name = "title", value = embed.title),
        jsonString(name = "description", value = embed.description),
        jsonString(name = "url", value = embed.url),
        jsonString(name = "timestamp", value = embed.timestamp),
        embed.color?.let { "\"color\":$it" },
        embed.footer?.let { footerToJson(it) },
        embed.image?.let { "\"image\":${jsonObject(jsonString(name = "url", value = it.url))}" },
        embed.thumbnail?.let { "\"thumbnail\":${jsonObject(jsonString(name = "url", value = it.url))}" },
        embed.author?.let { authorToJson(it) },
        embed.fields?.let { fields -> "\"fields\":[${fields.joinToString(",") { fieldToJson(it) }}]" }
    )

    private fun footerToJson(footer: DiscordEmbedFooter): String? = footer.text?.let { text ->
        "\"footer\":${jsonObject(jsonString(name = "text", value = text), jsonString(name = "icon_url", value = footer.iconUrl))}"
    }

    private fun authorToJson(author: DiscordEmbedAuthor): String? = author.name?.let { name ->
        val body = jsonObject(
            jsonString(name = "name", value = name),
            jsonString(name = "url", value = author.url),
            jsonString(name = "icon_url", value = author.iconUrl)
        )

        "\"author\":$body"
    }

    private fun fieldToJson(field: DiscordEmbedField): String = jsonObject(
        jsonString(name = "name", value = field.name),
        jsonString(name = "value", value = field.value),
        field.inline?.let { "\"inline\":$it" }
    )

    private fun jsonString(name: String, value: String?): String? = value?.let { "\"$name\":\"${escape(it)}\"" }

    private fun jsonObject(vararg members: String?): String = members.filterNotNull().joinToString(separator = ",", prefix = "{", postfix = "}")
}

