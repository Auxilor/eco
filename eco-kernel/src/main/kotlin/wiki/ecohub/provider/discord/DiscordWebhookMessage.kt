package wiki.ecohub.provider.discord

/**
 * Data class representing the payload that can be sent to Discord webhooks.
 * Contains simple message fields and optional embeds.
 *
 * @property content    The message content.
 * @property username   Optional username override.
 * @property avatarUrl Optional avatar URL override.
 * @property tts        Optional TTS flag.
 * @property embeds     Optional embeds list.
 */
class DiscordWebhookMessage(
    /** Message content (plain text). Max length enforced by Discord. */
    @JvmField val content: String?,

    /** Optional username to override the webhook default. */
    @JvmField val username: String?,

    /** Optional avatar URL to override the webhook default. */
    @JvmField val avatarUrl: String?,

    /** Whether the message should be read as TTS (text-to-speech). */
    @JvmField val tts: Boolean?,

    /** Optional list of embeds attached to the message. */
    @JvmField val embeds: List<DiscordEmbed>?
)
