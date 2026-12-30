package wiki.ecohub.provider.discord

/**
 * Footer block for a Discord embed containing text and an optional icon URL.
 *
 * @property text     Footer text.
 * @property iconUrl Optional icon URL.
 */
class DiscordEmbedFooter(
    /** Footer text shown in the embed. */
    @JvmField val text: String?,

    /** Optional icon URL displayed next to the footer text. */
    @JvmField val iconUrl: String?
)
