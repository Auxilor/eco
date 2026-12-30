package wiki.ecohub.core.plugin.startup

import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.config.CapturingLogger
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger

class LatestVersionsTests {
    private val logger = CapturingLogger()

    private val requests = AtomicInteger()

    private var status = 200

    private var body = """{"versions":{"ecoitems":"2027.01","ecopets":"2026.52.1"}}"""

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { exchange ->
            requests.incrementAndGet()
            val bytes = body.toByteArray()
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        start()
    }

    private val versions = LatestVersions(logger.logger, "http://127.0.0.1:${server.address.port}/")

    @AfterEach
    fun stopServer() {
        server.stop(0)
    }

    @Test
    fun `one request serves all plugins`() {
        assertEquals("2027.01", versions["ecoitems"])
        assertEquals("2026.52.1", versions["EcoPets"])
        assertEquals(1, requests.get())
    }

    @Test
    fun `unlisted has no version`() {
        assertNull(versions["ecoutilities"])
        assertTrue(logger.warnings.isEmpty())
    }

    @Test
    fun `a failed lookup warns once`() {
        status = 404

        assertNull(versions["ecoitems"])
        assertNull(versions["ecopets"])
        assertEquals(1, logger.warnings.size)
        assertEquals(1, requests.get())
    }

    @Test
    fun `a bad answer gives no versions`() {
        body = "<html></html>"

        assertNull(versions["ecoitems"])
        assertEquals(1, logger.warnings.size)
    }
}
