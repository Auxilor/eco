package wiki.ecohub.gradle

import groovy.json.JsonOutput
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.provider.Property
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.MessageDigest
import java.time.Duration
import java.util.HexFormat
import java.util.zip.ZipFile

/** The manifest every module jar carries, read by eco's ExtensionManifest. */
private const val MANIFEST = "extension.yml"

private const val CONNECT_TIMEOUT_SECONDS = 10L

private const val REQUEST_TIMEOUT_SECONDS = 30L

/**
 * Adds the SHA-256 of every built module jar to the verified modules on EcoHub, which eco checks
 * bundled modules against.
 *
 * The list only ever grows: EcoHub keeps the hashes it already has, so jars from earlier releases
 * stay trusted.
 *
 * Skipped when [apiKey] is not set, so builds without one still work. A blank key fails, as that is
 * what a missing CI secret looks like.
 */
@UntrackedTask(because = "Updates a list kept on EcoHub")
abstract class VerifiedModulesTask : DefaultTask() {
    /** The shaded module jars. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val modules: ConfigurableFileCollection

    /** The URL the hashes are posted to. */
    @get:Internal
    abstract val url: Property<String>

    /** A super admin's EcoHub API key with the Verify modules permission. */
    @get:Internal
    abstract val apiKey: Property<String>

    init {
        url.convention("https://ecohub.wiki/api/admin/modules/verified")
        onlyIf("an EcoHub modules key is set") { apiKey.isPresent }
    }

    /**
     * Post the hash of every module jar.
     */
    @TaskAction
    fun update() {
        val key = apiKey.get().trim()
        if (key.isEmpty()) {
            throw GradleException("The EcoHub modules key is blank")
        }

        val builds = modules.files
            .filter { it.isFile && it.extension.equals("jar", ignoreCase = true) }
            .sortedBy { it.name }
            .map { jar ->
                val (id, version) = readManifest(jar)
                mapOf("id" to id, "version" to version, "sha256" to sha256(jar))
            }

        val response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS)).build().use { client ->
            client.send(
                HttpRequest.newBuilder(URI.create(url.get()))
                    .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(mapOf("modules" to builds))))
                    .build(),
                HttpResponse.BodyHandlers.ofString()
            )
        }

        if (response.statusCode() != HttpURLConnection.HTTP_OK) {
            throw GradleException("EcoHub refused the module hashes: HTTP ${response.statusCode()} ${response.body()}")
        }

        logger.lifecycle("Sent ${builds.size} module hashes to EcoHub: ${response.body()}")
    }

    private fun readManifest(jar: File): Pair<String, String> = ZipFile(jar).use { zip ->
        val entry = zip.getEntry(MANIFEST) ?: throw GradleException("${jar.name} has no $MANIFEST")
        val lines = zip.getInputStream(entry).bufferedReader().readLines()

        fun field(name: String) = lines.firstOrNull { it.startsWith("$name:") }
            ?.run { substringAfter(":").trim().trim('"', '\'') }
            ?: throw GradleException("${jar.name} has no $name in $MANIFEST")

        field("id") to field("version")
    }

    private fun sha256(file: File): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(file.readBytes()))
}
