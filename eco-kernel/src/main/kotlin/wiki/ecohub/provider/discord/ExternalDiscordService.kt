package wiki.ecohub.provider.discord

import wiki.ecohub.provider.ExternalProviderService
import java.util.concurrent.CompletableFuture

/**
 * Queries [DiscordProvider]s. Only one provider is expected; the first one found is used.
 */
object ExternalDiscordService : ExternalProviderService<DiscordProvider>() {
    /**
     * Execute a webhook with a JSON payload.
     *
     * @param webhookUrl The full webhook URL.
     * @param message    The message payload.
     * @param wait       If true, ask Discord to return the created message JSON.
     * @return The response body when available, or null if there is no provider or it failed.
     */
    fun executeWebhookJson(
        webhookUrl: String,
        message: DiscordWebhookMessage,
        wait: Boolean
    ): CompletableFuture<String?> {
        return providers.firstSafely(
            { it.executeWebhookJson(webhookUrl, message, wait) },
            CompletableFuture.completedFuture(null)
        )
    }

    /**
     * Execute a webhook with a single file attachment.
     *
     * @param webhookUrl The full webhook URL.
     * @param message    The message payload.
     * @param fileName   The filename to send.
     * @param fileBytes  The file contents.
     * @param mimeType   The file mime type.
     * @param wait       If true, ask Discord to return the created message JSON.
     * @return The response body when available, or null if there is no provider or it failed.
     */
    fun executeWebhookWithFile(
        webhookUrl: String,
        message: DiscordWebhookMessage,
        fileName: String,
        fileBytes: ByteArray,
        mimeType: String,
        wait: Boolean
    ): CompletableFuture<String?> {
        return providers.firstSafely(
            { it.executeWebhookWithFile(webhookUrl, message, fileName, fileBytes, mimeType, wait) },
            CompletableFuture.completedFuture(null)
        )
    }

    /**
     * Send plain text content to a webhook.
     *
     * @param webhookUrl The full webhook URL.
     * @param content    The content.
     * @return The response body when available, or null.
     */
    fun sendContent(webhookUrl: String, content: String): CompletableFuture<String?> = executeWebhookJson(webhookUrl, DiscordWebhookMessage(content, null, null, null, null), false)

    /**
     * Send plain text content to a webhook, and wait for the created message.
     *
     * @param webhookUrl The full webhook URL.
     * @param content    The content.
     * @return The created message JSON when available, or null.
     */
    fun sendContentWithWait(webhookUrl: String, content: String): CompletableFuture<String?> = executeWebhookJson(webhookUrl, DiscordWebhookMessage(content, null, null, null, null), true)

    /**
     * Shut down every provider that holds resources.
     */
    fun shutdown() {
        providers.forEachSafely { (it as? ShutdownAware)?.shutdown() }
    }
}
