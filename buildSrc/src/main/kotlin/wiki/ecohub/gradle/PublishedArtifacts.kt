package wiki.ecohub.gradle

import org.gradle.api.GradleException
import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.MessageDigest
import java.time.Duration
import java.util.HexFormat

private const val CONNECT_TIMEOUT_SECONDS = 10L

private const val REQUEST_TIMEOUT_SECONDS = 30L

/**
 * What Gradle uploads for a version, in part: the jar goes first, then the pom, each followed by its
 * checksums. The pom's MD5 is the last one Gradle insists on, so with it there, so is the rest.
 */
private val UPLOADED = listOf("jar", "pom", "pom.md5")

/**
 * Looks up which artifacts are already on the Maven repository at [url], which must allow anonymous
 * reads.
 */
internal class PublishedArtifacts(private val url: String) {
    /**
     * If this version is already published.
     *
     * @throws GradleException If only part of it is there, or the repository gives no clear answer.
     */
    fun contains(group: String, artifact: String, version: String): Boolean {
        val folder = folder(group, artifact, version)

        val (present, missing) = client().use { client ->
            UPLOADED.map { "$artifact-$version.$it" }.partition { client.exists("$folder/$it") }
        }

        if (present.isNotEmpty() && missing.isNotEmpty()) {
            throw GradleException(
                "$group:$artifact:$version is only partly published: $folder has ${present.joinToString()} " +
                    "but not ${missing.joinToString()}. Published files can't be overwritten, so raise the " +
                    "version, or remove this one from the server, and publish again"
            )
        }

        return missing.isEmpty()
    }

    /**
     * The SHA-256 of this version's published jar, or null if this version is not published.
     *
     * @throws GradleException If only part of it is there, or the repository gives no clear answer.
     */
    fun sha256(group: String, artifact: String, version: String): String? {
        if (!contains(group, artifact, version)) {
            return null
        }

        val file = "${folder(group, artifact, version)}/$artifact-$version.jar"
        val request = HttpRequest.newBuilder(URI.create(file))
            .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
            .build()

        val response = try {
            client().use { it.send(request, HttpResponse.BodyHandlers.ofByteArray()) }
        } catch (e: IOException) {
            throw GradleException("Could not download $file: $e", e)
        }

        if (response.statusCode() != HttpURLConnection.HTTP_OK) {
            throw GradleException("Could not download $file: HTTP ${response.statusCode()}")
        }

        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(response.body()))
    }

    private fun folder(group: String, artifact: String, version: String): String =
        "${url.trimEnd('/')}/${group.replace('.', '/')}/$artifact/$version"

    private fun client(): HttpClient =
        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS)).build()

    private fun HttpClient.exists(file: String): Boolean {
        val request = HttpRequest.newBuilder(URI.create(file))
            .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
            .method("HEAD", HttpRequest.BodyPublishers.noBody())
            .build()

        val status = try {
            send(request, HttpResponse.BodyHandlers.discarding()).statusCode()
        } catch (e: IOException) {
            throw GradleException("Could not check if $file is already published: $e", e)
        }

        return when (status) {
            HttpURLConnection.HTTP_OK -> true
            HttpURLConnection.HTTP_NOT_FOUND -> false
            else -> throw GradleException("Could not check if $file is already published: HTTP $status")
        }
    }
}

/** The end of a dev build's version, such as `2027.02-dev.3`. */
private val DEV_SUFFIX = Regex("-dev\\.[0-9]+$")

/**
 * The version to build a module as, when eco is built as [ecoVersion].
 *
 * This is [moduleVersion], except on a dev build of eco. A module that isn't released yet then gets eco's
 * `-dev.N` as well, as [moduleVersion] itself can only be published once, by the release. Servers replace
 * an older dev build with a newer one, and any of them with the release.
 *
 * Only a dev build reads the Maven repository at [url]. A module counts as released once all of its
 * [artifacts] are on it.
 */
fun moduleBuildVersion(
    moduleVersion: String,
    ecoVersion: String,
    group: String,
    artifacts: List<String>,
    url: String
): String {
    val suffix = DEV_SUFFIX.find(ecoVersion)?.value ?: return moduleVersion
    val published = PublishedArtifacts(url)

    return if (artifacts.all { published.contains(group, it, moduleVersion) }) moduleVersion else moduleVersion + suffix
}

/**
 * Skip this task if it publishes to the repository named [repositoryName] and the version is already
 * on it, read from [url]. Checked only when the task is about to run.
 */
fun PublishToMavenRepository.skipIfPublished(repositoryName: String, url: String) {
    // The repository and publication are set after this is called, and aren't there to read once the
    // configuration cache is in use, so take what's needed from them in a provider.
    val coordinates = project.provider {
        if (repository.name == repositoryName) {
            listOf(publication.groupId, publication.artifactId, publication.version)
        } else {
            emptyList()
        }
    }

    onlyIf("the version is not already published") {
        val parts = coordinates.get()
        if (parts.isEmpty()) {
            return@onlyIf true
        }

        val (group, artifact, version) = parts
        val published = try {
            PublishedArtifacts(url).contains(group, artifact, version)
        } catch (e: GradleException) {
            // Gradle's own report of a failed onlyIf leaves out the reason.
            logger.error(e.message)
            throw e
        }

        if (published) {
            logger.lifecycle("Skipping $group:$artifact:$version, as it is already published")
        }
        !published
    }
}
