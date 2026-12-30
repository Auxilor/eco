package wiki.ecohub.modules.discord.webhook

import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.discord.DiscordProvider
import wiki.ecohub.provider.discord.DiscordWebhookMessage
import wiki.ecohub.provider.discord.ShutdownAware
import java.util.concurrent.CompletableFuture

/**
 * Implementation of the API's DiscordProvider using the internal DiscordWebhookClient.
 * The client manages its own queued worker thread, which is shut down when this provider unloads.
 */
class DiscordProviderImpl(plugin: BaseEcoPlugin) : DiscordProvider, ShutdownAware {
    private val client = DiscordWebhookClient(plugin)

    override fun shutdown() {
        client.shutdown()
    }

    override fun onUnload(plugin: BaseEcoPlugin) {
        shutdown()
        super.onUnload(plugin)
    }

    override fun executeWebhookJson(webhookUrl: String, message: DiscordWebhookMessage, wait: Boolean): CompletableFuture<String?> = client.executeWebhookJson(webhookUrl, convertMessage(message), wait)

    override fun executeWebhookWithFile(webhookUrl: String, message: DiscordWebhookMessage, fileName: String, fileBytes: ByteArray, mimeType: String, wait: Boolean): CompletableFuture<String?> = client.executeWebhookWithFile(webhookUrl, convertMessage(message), fileName, fileBytes, mimeType, wait)

    private fun convertMessage(msg: DiscordWebhookMessage): DiscordWebhookMessage =
        DiscordWebhookMessage(content = msg.content, username = msg.username, avatarUrl = msg.avatarUrl, tts = msg.tts == true, embeds = msg.embeds)
}
