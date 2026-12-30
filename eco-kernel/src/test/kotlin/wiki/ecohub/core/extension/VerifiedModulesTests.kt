package wiki.ecohub.core.extension

import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import wiki.ecohub.config.CapturingLogger
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.file.Path

class VerifiedModulesTests {
    @TempDir
    lateinit var dir: Path

    private val logger = CapturingLogger()

    private var status = 200

    private var body = ""

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { exchange ->
            val bytes = body.toByteArray()
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        start()
    }

    private val cache: File
        get() = dir.resolve("eco/verified-modules.json").toFile()

    private val sha = "a".repeat(64)

    @AfterEach
    fun stopServer() {
        server.stop(0)
    }

    private fun list(vararg shas: String): String =
        shas.joinToString(separator = ",", prefix = "{\"verified\":[", postfix = "]}") { "{\"id\":\"menus\",\"version\":\"1\",\"sha256\":\"$it\"}" }

    private fun fetch(): Set<String> =
        VerifiedModules(logger.logger, cache, "http://127.0.0.1:${server.address.port}/").fetch()

    @Test
    fun `fetches and saves the list`() {
        body = list(sha.uppercase())

        assertEquals(setOf(sha), fetch())
        assertEquals(body, cache.readText())
    }

    @Test
    fun `newer list replaces saved one`() {
        body = list(sha)
        fetch()
        body = list("b".repeat(64))

        assertEquals(setOf("b".repeat(64)), fetch())
        assertEquals(body, cache.readText())
    }

    @Test
    fun `uses saved list when offline`() {
        body = list(sha)
        fetch()
        server.stop(0)

        assertEquals(setOf(sha), fetch())
        assertTrue(logger.warnings.any { "using the last list fetched" in it })
    }

    @Test
    fun `bad answers keep saved list`() {
        body = list(sha)
        fetch()
        val saved = cache.readText()

        for ((badStatus, badBody) in listOf(503 to list("b".repeat(64)), 200 to "<html>", 200 to "{}", 200 to list())) {
            status = badStatus
            body = badBody

            assertEquals(setOf(sha), fetch())
            assertEquals(saved, cache.readText())
        }
    }

    @Test
    fun `no list verifies nothing`() {
        status = 404

        assertEquals(emptySet<String>(), fetch())
        assertFalse(cache.exists())
    }
}
