package wiki.ecohub.modules.discord.webhook

import wiki.ecohub.core.plugin.BaseEcoPlugin
import wiki.ecohub.provider.discord.DiscordWebhookMessage
import wiki.ecohub.provider.discord.JsonUtils
import wiki.ecohub.util.attempt
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CompletableFuture
import java.util.concurrent.LinkedBlockingDeque
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

private const val POLL_MILLIS = 500L
private const val MILLIS_PER_SECOND = 1000
private const val TOO_MANY_REQUESTS = 429
private const val FIRST_SUCCESS = 200
private const val LAST_SUCCESS = 299

private const val CONNECT_TIMEOUT_MILLIS = 10_000

/**
 * Discord webhook client that queues outgoing requests and executes them one at a time on a
 * dedicated daemon thread. After each successful response the worker inspects Discord's
 * rate-limit headers and sleeps when the bucket is exhausted. HTTP 429 responses cause the
 * request to be placed back at the front of the queue and the thread to sleep for the duration
 * specified by the Retry-After header before retrying.
 *
 * All public methods return a [CompletableFuture] that is completed (on the worker thread) once
 * the request has actually been sent and a final response obtained; the caller's thread never
 * blocks.
 */
class DiscordWebhookClient(private val plugin: BaseEcoPlugin) {

    /**
     * A POST request. java.net.http is Java 11+, so requests go through [HttpURLConnection].
     */
    private class WebhookRequest(
        val url: String,
        val contentType: String,
        val body: ByteArray,
        val timeoutMs: Int
    )

    private class WebhookResponse(
        val status: Int,
        val body: String,
        private val headers: Map<String, String>
    ) {
        /** Header lookup, case-insensitive like HTTP. */
        fun header(name: String): String? = headers[name.lowercase()]
    }

    /** A request that has been placed in the send queue. */
    private data class QueuedRequest(
        val httpRequest: WebhookRequest,
        val resultFuture: CompletableFuture<String?>,
        /** If true the response body is forwarded to the future; otherwise null is used. */
        val returnBody: Boolean
    )

    /**
     * Unbounded double-ended blocking queue. Normal enqueue uses [LinkedBlockingDeque.put] (tail);
     * retries after 429 use [LinkedBlockingDeque.putFirst] (head) so they are retried immediately
     * after the sleep, ahead of any newly queued requests.
     */
    private val queue = LinkedBlockingDeque<QueuedRequest>()

    private val running = AtomicBoolean(true)

    init {
        val workerThread = Thread(::processQueue, "eco-discord-webhook-worker")
        workerThread.isDaemon = true
        workerThread.start()
    }

    // -------------------------------------------------------------------------
    // Worker
    // -------------------------------------------------------------------------

    // Implementation notes:
    // - `val resp = send(item.httpRequest)`: Blocking send on the worker thread — main/server thread is never touched.
    // - `val retryAfterSec = resp.header("Retry-After")`: Discord rate-limited us. Sleep for Retry-After, then push the request
    //   back to the front of the queue so it is the next one attempted.
    private fun processQueue() {
        while ((running.get() || queue.isNotEmpty()) && !Thread.currentThread().isInterrupted) {
            val item = nextRequest() ?: continue

            attempt {
                val resp = send(item.httpRequest)
                val status = resp.status

                when {
                    status == TOO_MANY_REQUESTS -> {
                        val retryAfterSec = resp.header("Retry-After")?.toDoubleOrNull() ?: 1.0
                        val isGlobal = resp.header("X-RateLimit-Global").equals("true", ignoreCase = true)
                        plugin.logger.warning(
                            "Discord webhook rate-limited (429, global=$isGlobal). " +
                                "Retrying after ${retryAfterSec}s — request re-queued at front."
                        )
                        queue.putFirst(item)
                        sleep((retryAfterSec * MILLIS_PER_SECOND).toLong())
                    }

                    status in FIRST_SUCCESS..LAST_SUCCESS -> {
                        plugin.logger.fine("Discord webhook sent successfully: $status")
                        item.resultFuture.complete(if (item.returnBody) resp.body else null)
                        respectBucket(resp)
                    }

                    else -> {
                        plugin.logger.warning("Discord webhook failed: $status -> ${resp.body}")
                        item.resultFuture.complete(null)
                        respectBucket(resp)
                    }
                }
            }.onFailure { ex ->
                plugin.logger.warning("Discord webhook exception: ${ex.message.orEmpty()}")
                item.resultFuture.complete(null)
            }
        }
    }

    private fun nextRequest(): QueuedRequest? = try {
        queue.poll(POLL_MILLIS, TimeUnit.MILLISECONDS)
    } catch (_: InterruptedException) {
        Thread.currentThread().interrupt()
        null
    }

    /**
     * After a non-429 response, check whether the rate-limit bucket has been exhausted and,
     * if so, sleep until Discord resets it (X-RateLimit-Reset-After).
     */
    private fun respectBucket(resp: WebhookResponse) {
        val remaining = resp.header("X-RateLimit-Remaining")?.toIntOrNull() ?: 1
        if (remaining > 0) {
            return
        }

        val resetAfterSec = resp.header("X-RateLimit-Reset-After")?.toDoubleOrNull() ?: 0.0
        if (resetAfterSec > 0) {
            val waitMs = (resetAfterSec * MILLIS_PER_SECOND).toLong() + 50
            plugin.logger.fine(
                "Discord webhook bucket exhausted (remaining=0). " +
                        "Waiting ${resetAfterSec}s before next request."
            )
            sleep(waitMs)
        }
    }

    private fun send(request: WebhookRequest): WebhookResponse {
        val connection = URL(request.url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = CONNECT_TIMEOUT_MILLIS
            connection.readTimeout = request.timeoutMs
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", request.contentType)
            connection.outputStream.use { it.write(request.body) }

            val status = connection.responseCode
            val stream = if (status >= 400) connection.errorStream else connection.inputStream
            val body = stream?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
            val headers = connection.headerFields
                .filterKeys { it != null }
                .mapKeys { (name, _) -> name.lowercase() }
                .mapValues { (_, values) -> values.firstOrNull().orEmpty() }

            return WebhookResponse(status, body, headers)
        } finally {
            connection.disconnect()
        }
    }

    private fun sleep(ms: Long) {
        if (ms <= 0) return
        try {
            Thread.sleep(ms)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Queue a webhook execute request with a JSON payload.
     *
     * @param webhookUrl Full webhook URL (id/token).
     * @param message    The message payload.
     * @param wait       If true, ask Discord to return the created message JSON in the future value.
     * @return A [CompletableFuture] completed on the worker thread once the request is processed.
     */
    fun executeWebhookJson(
        webhookUrl: String,
        message: DiscordWebhookMessage,
        wait: Boolean = false
    ): CompletableFuture<String?> {
        val url = buildUrl(webhookUrl, wait)
        val json = JsonUtils.toJson(message)
        val req = WebhookRequest(url, "application/json", json.toByteArray(Charsets.UTF_8), timeoutMs = 15_000)

        plugin.logger.fine("Queuing Discord webhook (JSON) to $url | payload: $json")
        return enqueue(req, wait)
    }

    /**
     * Queue a webhook execute request with a single file attachment (multipart/form-data).
     *
     * Implementation notes:
     * - `baos.write("--$boundary$nl".toByteArray())`: payload_json part
     * - `baos.write("--$boundary$nl".toByteArray())`: file part
     *
     * @param webhookUrl Full webhook URL (id/token).
     * @param message    The message payload sent as the `payload_json` part.
     * @param fileName   Filename for the attachment.
     * @param fileBytes  File contents as a byte array.
     * @param mimeType   MIME type for the attachment (e.g. "image/png").
     * @param wait       If true, ask Discord to return the created message JSON in the future value.
     * @return A [CompletableFuture] completed on the worker thread once the request is processed.
     */
    fun executeWebhookWithFile(
        webhookUrl: String,
        message: DiscordWebhookMessage,
        fileName: String,
        fileBytes: ByteArray,
        mimeType: String = "application/octet-stream",
        wait: Boolean = false
    ): CompletableFuture<String?> {
        val boundary = "----eco-webhook-${System.currentTimeMillis()}"
        val url = buildUrl(webhookUrl, wait)
        val payloadJson = JsonUtils.toJson(message)
        val nl = "\r\n"

        val baos = ByteArrayOutputStream()
        baos.write("--$boundary$nl".toByteArray())
        baos.write("Content-Disposition: form-data; name=\"payload_json\"$nl".toByteArray())
        baos.write("Content-Type: application/json$nl$nl".toByteArray())
        baos.write(payloadJson.toByteArray())
        baos.write(nl.toByteArray())
        baos.write("--$boundary$nl".toByteArray())
        baos.write("Content-Disposition: form-data; name=\"file\"; filename=\"$fileName\"$nl".toByteArray())
        baos.write("Content-Type: $mimeType$nl$nl".toByteArray())
        baos.write(fileBytes)
        baos.write(nl.toByteArray())
        baos.write("--$boundary--$nl".toByteArray())

        val req = WebhookRequest(
            url,
            "multipart/form-data; boundary=$boundary",
            baos.toByteArray(),
            timeoutMs = 60_000
        )

        plugin.logger.fine(
            "Queuing Discord webhook (multipart) to $url | " +
                "payload_json=$payloadJson | file=$fileName (${fileBytes.size} bytes)"
        )
        return enqueue(req, wait)
    }

    /** Convenience: send plain text, fire-and-forget (wait=false). */
    fun sendContent(webhookUrl: String, content: String): CompletableFuture<String?> =
        executeWebhookJson(webhookUrl, DiscordWebhookMessage(content, null, null, null, null), wait = false)

    /** Convenience: send plain text and wait for created message JSON. */
    fun sendContentWithWait(webhookUrl: String, content: String): CompletableFuture<String?> =
        executeWebhookJson(webhookUrl, DiscordWebhookMessage(content, null, null, null, null), wait = true)

    /**
     * Signal the worker to stop after draining remaining queued requests.
     * Should be called when the plugin is disabled.
     */
    fun shutdown() {
        running.set(false)
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private fun enqueue(req: WebhookRequest, returnBody: Boolean): CompletableFuture<String?> {
        val future = CompletableFuture<String?>()
        queue.put(QueuedRequest(req, future, returnBody))
        return future
    }

    private fun buildUrl(webhookUrl: String, wait: Boolean): String {
        if (!wait) return webhookUrl
        return if (webhookUrl.contains('?')) "$webhookUrl&wait=true" else "$webhookUrl?wait=true"
    }
}
