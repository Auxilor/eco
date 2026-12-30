package wiki.ecohub.provider.discord

import wiki.ecohub.provider.ServicedProvider
import java.util.concurrent.CompletableFuture

/**
 * Integration point for Discord webhooks.
 *
 * This does not wrap a third-party plugin: eco ships its own webhook client in the
 * discord module, which registers into [ExternalDiscordService]. Only a single implementation is used at a time,
 * so this is registered through [ExternalDiscordService.registerProvider] rather than
 * an [IntegrationRegistry].
 *
 * @see ExternalDiscordService
 */
interface DiscordProvider : ServicedProvider<DiscordProvider> {
    /**
     * Execute a webhook with a JSON payload.
     *
     * @param webhookUrl The full webhook URL (id/token).
     * @param message    The message payload.
     * @param wait       If true, ask Discord to return the created message JSON.
     * @return A CompletableFuture containing the response body when available, or null on failure.
     */
    fun executeWebhookJson(
        webhookUrl: String,
        message: DiscordWebhookMessage,
        wait: Boolean
    ): CompletableFuture<String?>

    /**
     * Execute a webhook with a single file attachment.
     *
     * @param webhookUrl The full webhook URL.
     * @param message    The message payload (payload_json).
     * @param fileName   The filename to send.
     * @param fileBytes  The file contents as bytes.
     * @param mimeType   The file mime type (e.g. image/png).
     * @param wait       If true, ask Discord to return the created message JSON.
     * @return A CompletableFuture containing the response body when available, or null on failure.
     */
    fun executeWebhookWithFile(
        webhookUrl: String,
        message: DiscordWebhookMessage,
        fileName: String,
        fileBytes: ByteArray,
        mimeType: String,
        wait: Boolean
    ): CompletableFuture<String?>

    override val service get() = ExternalDiscordService
}
