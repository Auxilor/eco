package wiki.ecohub.provider.discord

/**
 * Simple wrapper for media (image/thumbnail) used in Discord embeds.
 *
 * @property url The URL of the media.
 */
class DiscordEmbedMedia(
    /** URL of the media resource. */
    @JvmField val url: String
)
