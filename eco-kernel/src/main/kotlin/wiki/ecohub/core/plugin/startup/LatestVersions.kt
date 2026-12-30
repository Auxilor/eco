package wiki.ecohub.core.plugin.startup

import com.google.gson.JsonParser
import wiki.ecohub.core.Eco
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.logging.Logger

/**
 * The latest version of everything on EcoHub, fetched once, when first asked for.
 *
 * @param logger Where a failed lookup is logged.
 * @param url    The URL of the list.
 */
internal class LatestVersions(
    private val logger: Logger,
    private val url: String = LOOKUP_URL
) {
    private val versions: Map<String, String> by lazy {
        runCatching { parse(download()) }
            .onFailure { logger.warning("Failed to check for updates on EcoHub: $it") }
            .getOrDefault(emptyMap())
    }

    /**
     * Get the latest version of a resource.
     *
     * The first call blocks until EcoHub answers or the request times out.
     *
     * @param ecoHubId The slug of the resource's EcoHub page.
     * @return The version, or null if there is none or the lookup failed.
     */
    operator fun get(ecoHubId: String): String? = versions[ecoHubId.lowercase()]

    private fun download(): String {
        val connection = URL(url).openConnection() as HttpURLConnection

        return try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "eco")

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }

            connection.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(body: String): Map<String, String> =
        JsonParser.parseString(body).asJsonObject.getAsJsonObject("versions")
            .entrySet()
            .associate { (id, version) -> id.lowercase() to version.asString }

    /**
     * Static members of [LatestVersions].
     */
    companion object {
        /**
         * The versions every plugin's [UpdateChecker] reads, so a server makes one request.
         */
        val shared: LatestVersions by lazy { LatestVersions(Eco.get().getEcoPlugin().logger) }

        private const val LOOKUP_URL = "https://ecohub.wiki/api/public/versions/latest"
        private const val TIMEOUT_MILLIS = 5000
    }
}
