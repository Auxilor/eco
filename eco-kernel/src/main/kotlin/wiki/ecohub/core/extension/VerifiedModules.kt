package wiki.ecohub.core.extension

import com.google.gson.JsonParser
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.logging.Level
import java.util.logging.Logger

/**
 * The SHA-256 hashes of the bundled modules eco trusts, as listed on EcoHub.
 *
 * Every list fetched is saved to [cache], which is used while EcoHub cannot be reached.
 *
 * @param logger Where failed lookups are logged.
 * @param cache  The file the last fetched list is saved to.
 * @param url    The URL of the list.
 */
internal class VerifiedModules(
    private val logger: Logger,
    private val cache: File,
    private val url: String = LOOKUP_URL
) {
    /**
     * Get the hashes from EcoHub, or the last fetched ones if that fails.
     *
     * Blocks until EcoHub answers or the request times out.
     *
     * @return The hashes, as lowercase hex, or an empty set if there are none to use.
     */
    fun fetch(): Set<String> = runCatching {
        val body = download()
        parse(body).also { save(body) }
    }.getOrElse { exception ->
        val cached = readCache()

        if (cached.isEmpty()) {
            logger.severe("Could not get the verified modules from EcoHub, and no earlier list is saved: $exception")
        } else {
            logger.warning("Could not get the verified modules from EcoHub, using the last list fetched: $exception")
        }

        cached
    }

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

    private fun parse(body: String): Set<String> {
        val shas = JsonParser.parseString(body).asJsonObject.getAsJsonArray("verified")
            .map { it.asJsonObject.get("sha256").asString.lowercase() }
            .filter(SHA_PATTERN::matches)
            .toSet()

        if (shas.isEmpty()) {
            throw IOException("The list has no hashes")
        }

        return shas
    }

    private fun save(body: String) {
        runCatching {
            cache.absoluteFile.parentFile.mkdirs()

            val partial = File(cache.absoluteFile.parentFile, "${cache.name}.tmp")
            partial.writeText(body)
            Files.move(partial.toPath(), cache.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }.onFailure {
            logger.log(Level.WARNING, "Could not save the verified modules to ${cache.path}", it)
        }
    }

    private fun readCache(): Set<String> {
        if (!cache.isFile) {
            return emptySet()
        }

        return runCatching { parse(cache.readText()) }
            .onFailure { logger.log(Level.WARNING, "Could not read the verified modules saved in ${cache.path}", it) }
            .getOrDefault(emptySet())
    }

    /**
     * Static members of [VerifiedModules].
     */
    companion object {
        /**
         * The name of the file in eco's data folder holding the last fetched list.
         */
        const val CACHE_FILE = "verified-modules.json"

        private const val LOOKUP_URL = "https://ecohub.wiki/api/public/modules/verified"
        private const val TIMEOUT_MILLIS = 5000
        private val SHA_PATTERN = Regex("[0-9a-f]{64}")
    }
}
