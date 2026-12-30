package wiki.ecohub.modules.effectssystem.internal.effect.message

import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigArguments
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.discord.DiscordEmbed
import wiki.ecohub.provider.discord.DiscordEmbedAuthor
import wiki.ecohub.provider.discord.DiscordEmbedField
import wiki.ecohub.provider.discord.DiscordEmbedFooter
import wiki.ecohub.provider.discord.DiscordEmbedMedia
import wiki.ecohub.provider.discord.DiscordWebhookMessage
import wiki.ecohub.provider.discord.ExternalDiscordService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Sends a message to a Discord channel via a webhook URL.
 *
 * Reads `webhook_url`, `text`, `username`, `avatar_url`, `tts` and `embeds`.
 */
@RequiresModule("discord")
object EffectSendDiscordWebhook: Effect<NoCompileData>("send_discord_webhook") {
    override val description = "Sends a message to a Discord channel via a webhook URL."
    override val categories = setOf("chat")

    override val arguments: ConfigArguments = arguments {
        require(
            name = "webhook_url",
            message = "You must specify the webhook URL!",
            description = "The Discord webhook URL to send the message to.",
            type = ArgType.STRING,
            example = "https://discord.com/api/webhooks/123456789012345678/abcDEF-token"
        )
        require(
            name = "text",
            message = "You must specify the text to send!",
            description = "The message content to send to the webhook.",
            type = ArgType.STRING,
            example = "%player_name% just found a legendary item!"
        )
        optional(
            "username",
            description = "The display name to use for the webhook message.",
            type = ArgType.STRING
        )
        optional(
            "avatar_url",
            description = "A URL to an image to use as the webhook avatar. Taken literally: unlike username and text, this is not formatted, so placeholders in it are not replaced.",
            type = ArgType.STRING,
            example = "https://example.com/avatar.png"
        )
        optional(
            "tts",
            description = "Whether to send the message as text-to-speech.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "embeds",
            description = "A list of embed subsections to include in the webhook message, each with title, description, url, color, timestamp, author, footer, image, thumbnail, and fields.",
            type = ArgType.DYNAMIC,
            schema = DiscordEmbedSpec::class
        )
    }

    override val isPermanent = false

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val ctx = config.toPlaceholderContext(data)

        val webhookUrl = config.getFormattedString("webhook_url", ctx)

        val content = config.getFormattedString("text", ctx)

        val username = config.getFormattedStringOrNull("username", ctx)
        val avatarUrl = config.getStringOrNull("avatar_url")
        val tts = config.getBoolOrNull("tts") == true

        val embeds = config.getSubsectionsOrNull("embeds").orEmpty().map { buildEmbed(it, data) }

        val msg = DiscordWebhookMessage(content, username = username.orEmpty(), avatarUrl = avatarUrl.orEmpty(), tts, embeds)

        return runCatching {
            ExternalDiscordService.executeWebhookJson(webhookUrl, msg, false).exceptionally { e ->
                plugin.logger.warning("Failed to send webhook: ${e.message.orEmpty()}")
                null
            }
            true
        }.getOrElse { e ->
            plugin.logger.warning("Failed to send webhook: ${e.message.orEmpty()}")
            false
        }
    }
}

private fun buildEmbed(embedCfg: Config, data: TriggerData): DiscordEmbed {
    val ectx = embedCfg.toPlaceholderContext(data)

    val title = embedCfg.getFormattedStringOrNull("title", ectx)
    val description = embedCfg.getFormattedStringOrNull("description", ectx)
    val url = embedCfg.getStringOrNull("url")
    val color = embedCfg.getStringOrNull("color")?.run { removePrefix("#").toIntOrNull(16) }
    val timestamp = embedCfg.getStringOrNull("timestamp")

    val authorName = embedCfg.getFormattedStringOrNull("author.name", ectx)
    val authorUrl = embedCfg.getStringOrNull("author.url")
    val authorIcon = embedCfg.getStringOrNull("author.icon_url")

    val footerText = embedCfg.getFormattedStringOrNull("footer.text", ectx)
    val footerIcon = embedCfg.getStringOrNull("footer.icon_url")

    val imageUrl = embedCfg.getStringOrNull("image.url")
    val thumbnailUrl = embedCfg.getStringOrNull("thumbnail.url")

    val fields = embedCfg.getSubsectionsOrNull("fields").orEmpty().map { f ->
        DiscordEmbedField(
            name = f.getFormattedStringOrNull("name", ectx).orEmpty(),
            value = f.getFormattedStringOrNull("value", ectx).orEmpty(),
            inline = f.getBoolOrNull("inline") == true
        )
    }

    val footer = if (footerText != null || footerIcon != null) DiscordEmbedFooter(text = footerText, iconUrl = footerIcon) else null
    val image = imageUrl?.let { DiscordEmbedMedia(it) }
    val thumbnail = thumbnailUrl?.let { DiscordEmbedMedia(it) }
    val hasAuthor = authorName != null || authorUrl != null || authorIcon != null
    val author = if (hasAuthor) {
        DiscordEmbedAuthor(name = authorName, url = authorUrl, iconUrl = authorIcon)
    } else {
        null
    }

    return DiscordEmbed(title, description, url, timestamp, color, footer, image, thumbnail, author,
        fields.ifEmpty { null })
}
